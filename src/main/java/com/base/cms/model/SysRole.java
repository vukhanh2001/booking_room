package com.base.cms.model;

import com.base.cms.common.constant.SystemFlag;
import com.base.cms.model.auditing.AuditingEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.metamodel.StaticMetamodel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@StaticMetamodel(SysRole.class)
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_role")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SysRole extends AuditingEntity {
    @Column(length = 500)
    private String name;

    @Column(length = 100)
    private String code;

    @Column(length = 500)
    private String description;

    @Column(length = 20)
    private SystemFlag systemFlag;
} 
