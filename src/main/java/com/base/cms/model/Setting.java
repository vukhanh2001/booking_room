package com.base.cms.model;

import com.base.cms.model.auditing.AuditingEntity;
import jakarta.persistence.metamodel.StaticMetamodel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "setting")
@Data
@NoArgsConstructor
@AllArgsConstructor
@StaticMetamodel(Setting.class)
public class Setting extends AuditingEntity {
    @Lob
    private String contentSetting;

    @Column(length = 100)
    private String type;
} 
