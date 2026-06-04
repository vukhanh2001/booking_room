package com.base.cms.model;

import com.base.cms.model.auditing.AuditingEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_menu_button",
        uniqueConstraints = @UniqueConstraint(columnNames = {"menu_id", "button_key"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SysMenuButton extends AuditingEntity {

    @Column(name = "menu_id", nullable = false)
    private UUID menuId;

    @Column(name = "button_key", length = 100, nullable = false)
    private String buttonKey;

    @Column(name = "permission_code", length = 100, nullable = false)
    private String permissionCode;

    @Column(length = 255)
    private String label;

    private Integer sortOrder;
}
