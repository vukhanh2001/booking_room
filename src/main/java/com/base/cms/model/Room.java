package com.base.cms.model;

import com.base.cms.model.auditing.AuditingEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "room")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Room extends AuditingEntity {

    @Column(length = 30, nullable = false, unique = true)
    private String code;

    @Column(length = 255, nullable = false)
    private String name;

    @Column(length = 20, nullable = false)
    private String buildingCode;

    @Column(nullable = false)
    private Integer floor;

    /** LECTURE | LAB | STUDIO | SEMINAR */
    @Column(length = 30, nullable = false)
    private String roomType;

    /** IN_USE | AVAILABLE | MAINTENANCE | RESERVED */
    @Column(length = 30, nullable = false)
    private String status;

    @Column(nullable = false)
    private Integer capacity;

    @Column
    private Integer area;

    @Column(length = 1000)
    private String note;

    @Column
    private LocalDate lastCleaned;

    /** JSON string: {"projector":2,"ac":3,...} */
    @Column(columnDefinition = "TEXT")
    private String equipmentJson;
}
