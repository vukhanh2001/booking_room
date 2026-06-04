package com.base.cms.service.impl;

import com.base.cms.common.constant.LockFlag;
import com.base.cms.common.constant.SystemFlag;
import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.common.service.UserCacheEvictEvent;
import com.base.cms.dto.auth.ChangePasswordRequest;
import com.base.cms.dto.auth.ResetPasswordRequest;
import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.dto.sysRole.RoleInfo;
import com.base.cms.dto.user.SysUserSearchDTO;
import com.base.cms.dto.user.UserCreateRequest;
import com.base.cms.dto.user.UserIdRequest;
import com.base.cms.dto.user.UserInfoResponse;
import com.base.cms.dto.user.UserUpdateRequest;
import com.base.cms.dto.userRole.UserRoleProjection;
import com.base.cms.mapper.UserMapper;
import com.base.cms.model.SysUser;
import com.base.cms.repository.irepository.SysRoleRepository;
import com.base.cms.repository.irepository.SysUserRepository;
import com.base.cms.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.io.IOException;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import jakarta.servlet.http.HttpServletResponse;
import com.base.cms.common.util.ExcelUtil;

@Service
public class UserServiceImpl implements IUserService {
    private final SysUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final SysRoleRepository sysRoleRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Autowired
    public UserServiceImpl(SysUserRepository userRepository, PasswordEncoder passwordEncoder, UserMapper userMapper,
            SysRoleRepository sysRoleRepository, ApplicationEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
        this.sysRoleRepository = sysRoleRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public UserInfoResponse createUser(UserCreateRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException(MessageCode.USERNAME_ALREADY_EXISTS);
        }
        SysUser user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setSystemFlag(SystemFlag.NORMAL.getValue());
        user.setLockFlag(LockFlag.NORMAL.getValue());
        SysUser saved = userRepository.save(user);
        return userMapper.toResponse(saved);
    }

    @Override
    public UserInfoResponse updateUser(UserUpdateRequest request) {
        SysUser user = userRepository.findById(request.getId())
                .orElseThrow(() -> new BusinessException(MessageCode.USER_NOT_FOUND));
        userMapper.update(request, user);
        SysUser updated = userRepository.save(user);
        // Phát event xóa cache user info
        eventPublisher.publishEvent(new UserCacheEvictEvent(this, List.of(updated.getId())));
        return userMapper.toResponse(updated);
    }

    @Override
    public void deleteUser(UserIdRequest request) {
        int deletedCount = userRepository.softDeleteByIds(request.getIds());
        if (deletedCount == 0 && request.getIds() != null && !request.getIds().isEmpty()) {
            throw new BusinessException(MessageCode.USER_NOT_FOUND);
        }
    }

    @Override
    @Cacheable(value = "userInfo", key = "#id")
    public UserInfoResponse getUserDetail(UUID id) {
        SysUser user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MessageCode.USER_NOT_FOUND));
        UserInfoResponse response = userMapper.toResponse(user);

        List<UserRoleProjection> userRoles = sysRoleRepository.findUserRolesByUserIds(List.of(id));
        List<RoleInfo> roles = userRoles.stream()
                .map(r -> new RoleInfo(r.getRoleId(), r.getRoleName(), r.getRoleCode()))
                .toList();
        response.setRoles(roles);

        return response;
    }

    @Override
    public PageResponse<UserInfoResponse> searchUsers(SysUserSearchDTO searchDTO) {
        Page<SysUser> userPage = userRepository.findAllWithFilters(searchDTO);
        List<UUID> userIdsOnPage = userPage.getContent().stream()
                .map(SysUser::getId)
                .collect(Collectors.toList());
        List<UserRoleProjection> userRoles = sysRoleRepository.findUserRolesByUserIds(userIdsOnPage);
        Map<UUID, List<RoleInfo>> rolesByUserIdMap = userRoles.stream()
                .collect(Collectors.groupingBy(
                        UserRoleProjection::getUserId,
                        Collectors.mapping(
                                proj -> new RoleInfo(proj.getRoleId(), proj.getRoleName(), proj.getRoleCode()),
                                Collectors.toList())));
        Page<UserInfoResponse> userInfoResponsePage = userMapper.mapPageWithRoles(userPage, rolesByUserIdMap);
        return new PageResponse<>(userInfoResponsePage);
    }

    @Override
    public void changePassword(ChangePasswordRequest request) {
        SysUser user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new BusinessException(MessageCode.USER_NOT_FOUND));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException(MessageCode.PASSWORD_CHANGE_FAILED);
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        // Phát event xóa cache user info
        eventPublisher.publishEvent(new UserCacheEvictEvent(this, List.of(user.getId())));
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        SysUser user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new BusinessException(MessageCode.USER_NOT_FOUND));
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        // Phát event xóa cache user info
        eventPublisher.publishEvent(new UserCacheEvictEvent(this, List.of(user.getId())));
    }

    @Override
    public int lockUsers(UserIdRequest request) {
        int lockedCount = userRepository.updateLockStatusForIds(request.getIds(), LockFlag.LOCK);
        if (lockedCount == 0 && request.getIds() != null && !request.getIds().isEmpty()) {
            throw new BusinessException(MessageCode.USER_NOT_FOUND);
        }
        // Phát event xóa cache user info
        if (request.getIds() != null) {
            eventPublisher.publishEvent(new UserCacheEvictEvent(this, request.getIds()));
        }
        return lockedCount;
    }

    @Override
    public int unlockUsers(UserIdRequest request) {
        int unlockedCount = userRepository.updateLockStatusForIds(request.getIds(), LockFlag.NORMAL);
        if (unlockedCount == 0 && request.getIds() != null && !request.getIds().isEmpty()) {
            throw new BusinessException(MessageCode.USER_NOT_FOUND);
        }
        // Phát event xóa cache user info
        if (request.getIds() != null) {
            eventPublisher.publishEvent(new UserCacheEvictEvent(this, request.getIds()));
        }
        return unlockedCount;
    }

    @Override
    public void exportUsers(HttpServletResponse response) {
        try {
            Workbook workbook = ExcelUtil.createTemplate();
            Sheet sheet = workbook.getSheetAt(0);

            List<SysUser> users = userRepository.findAll();
            int rowIndex = 1; // 0 is header

            CellStyle cellStyle = workbook.createCellStyle();
            cellStyle.setBorderBottom(BorderStyle.THIN);
            cellStyle.setBorderTop(BorderStyle.THIN);
            cellStyle.setBorderLeft(BorderStyle.THIN);
            cellStyle.setBorderRight(BorderStyle.THIN);

            for (SysUser user : users) {
                Row row = sheet.createRow(rowIndex++);
                
                Cell cell0 = row.createCell(0);
                cell0.setCellValue(user.getUsername());
                cell0.setCellStyle(cellStyle);

                Cell cell1 = row.createCell(1);
                cell1.setCellValue("********");
                cell1.setCellStyle(cellStyle);

                Cell cell2 = row.createCell(2);
                cell2.setCellValue(user.getName());
                cell2.setCellStyle(cellStyle);

                Cell cell3 = row.createCell(3);
                cell3.setCellValue(user.getEmail());
                cell3.setCellStyle(cellStyle);

                Cell cell4 = row.createCell(4);
                cell4.setCellValue(user.getPhone() != null ? user.getPhone() : "");
                cell4.setCellStyle(cellStyle);
            }

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"users_export.xlsx\"");
            
            workbook.write(response.getOutputStream());
            workbook.close();
            
        } catch (IOException e) {
            throw new RuntimeException("Lỗi khi xuất file Excel", e);
        }
    }
}
