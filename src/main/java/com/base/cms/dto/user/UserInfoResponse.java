package com.base.cms.dto.user;

import com.base.cms.dto.sysRole.RoleInfo;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
public class UserInfoResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    
    private UUID id;
    private String username;
    private String name;
    private String email;
    private String phone;
    private String avatar;
    private String gender;
    private String province;
    private String ward;
    private String typeAccount;
    private String systemFlag;
    private String lockFlag;
    private String lockReason;
    private String address;
    private Instant birthday;
    private String language;
    private String department;
    private String title;
    private Boolean twoFA;
    private Instant lastLogin;
    private Boolean online;
    private Integer sessions;

    // Trường mới để chứa danh sách vai trò của người dùng
    private List<RoleInfo> roles;
} 
