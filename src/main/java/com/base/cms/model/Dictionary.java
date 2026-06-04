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
@Table(name = "dictionary")
@Data
@NoArgsConstructor
@AllArgsConstructor
@StaticMetamodel(Dictionary.class)
public class Dictionary extends AuditingEntity {
    @Column(length = 255)
    private String name;

    @Column(length = 255)
    private String nameEn;

    @Column(length = 500)
    private String description;

    @Column(length = 100)
    private String dictType;

    
    @Column(length = 20)
    private String systemFlag;

    
    @Column(length = 50)
    private String category;

    @Column(length = 10)
    private String lockFlag;
} 
