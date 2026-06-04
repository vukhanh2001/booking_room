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

import java.util.UUID;

@StaticMetamodel(SysMenu.class)
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_menu")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SysMenu extends AuditingEntity {
    @Column(length = 255)
    private String name;

    @Column(length = 255)
    private String enName;

    @Column(length = 500)
    private String description;

    private UUID parentId;

    @Column(length = 100)
    private String icon;

    @Column(length = 255)
    private String path;

    @Column(length = 100)
    private String componentKey;

    @Column(length = 10)
    private String visible;

    private Integer sortOrder;

    @Column(length = 50)
    private String menuType;

    
    @Column(length = 10)
    private String lockFlag;

    
    @Column(length = 20)
    private String systemFlag;
} 
