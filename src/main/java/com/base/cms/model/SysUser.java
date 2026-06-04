package com.base.cms.model;

import com.base.cms.common.constant.LockFlag;
import com.base.cms.model.auditing.AuditingEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.metamodel.StaticMetamodel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Instant;
import java.util.Collection;
import java.util.Collections;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_user")
@Data
@NoArgsConstructor
@AllArgsConstructor
@StaticMetamodel(SysUser.class)
public class SysUser extends AuditingEntity implements UserDetails {
    @Column(length = 100, nullable = false, unique = true)
    private String username;

    @Column(length = 255, nullable = false)
    private String password;

    @Column(length = 255)
    private String name;

    @Column(length = 100)
    private String email;

    @Column(length = 50)
    private String phone;

    @Column(length = 10)
    private String lockFlag;

    @Column(length = 255)
    private String avatar;

    @Column(length = 20)
    private String gender;

    @Column(length = 100)
    private String province;

    @Column(length = 100)
    private String ward;

    @Column(length = 50)
    private String typeAccount;

    @Column(length = 20)
    private String systemFlag;

    @Column(length = 500)
    private String address;

    private Instant birthday;

    @Column(length = 50)
    private String language;

    private Integer failedLoginAttempts;

    @Column(length = 100)
    private String department;

    @Column(length = 50)
    private String title;

    @Column
    private Boolean twoFA;

    @Column
    private Instant lastLogin;

    @Column(length = 500)
    private String lockReason;

    @Transient
    private Boolean online = false;

    @Transient
    private Integer sessions = 0;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.emptyList();
    }

    @Override
    public boolean isAccountNonExpired() {
        // Bạn có thể thêm một trường vào SysUser để quản lý việc này nếu cần.
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        // Sử dụng trường lockFlag hiện có để xác định trạng thái khóa.
        return !LockFlag.LOCK.getValue().equals(this.lockFlag);
    }

    @Override
    public boolean isCredentialsNonExpired() {
        // Trả về true nếu mật khẩu không bao giờ hết hạn.
        return true;
    }

    @Override
    public boolean isEnabled() {
        // Một người dùng được coi là "enabled" nếu họ chưa bị xóa mềm (soft-deleted).
        // Điều này được xác định bằng cách kiểm tra cờ isDelete trong AuditingEntity.
        // Trả về true nếu isDelete là false, ngược lại là false.
        return Boolean.FALSE.equals(this.getIsDelete());
    }

}
