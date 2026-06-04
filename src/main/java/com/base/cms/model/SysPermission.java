package com.base.cms.model;

import com.base.cms.model.auditing.AuditingEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.metamodel.StaticMetamodel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_permission")
@Data
@NoArgsConstructor
@AllArgsConstructor
@StaticMetamodel(SysPermission.class)
public class SysPermission extends AuditingEntity {
    @Column(length = 100, nullable = false)
    private String permission;

    @Column(length = 500)
    private String description;

    @Column(length = 10)
    private String systemFlag;

}
