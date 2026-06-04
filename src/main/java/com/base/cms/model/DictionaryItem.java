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
@Table(name = "dictionary_item")
@Data
@NoArgsConstructor
@AllArgsConstructor
@StaticMetamodel(DictionaryItem.class)
public class DictionaryItem extends AuditingEntity {
    @Column(name = "\"value\"", length = 255)
    private String value;

    @Column(length = 255)
    private String label;

    @Column(length = 255)
    private String labelEn;

    @Column(length = 500)
    private String description;

    @Column(length = 100)
    private String dictType;

    private Integer sortOrder;

    
    @Column(length = 10)
    private String lockFlag;

    
    @Column(length = 20)
    private String systemFlag;
} 
