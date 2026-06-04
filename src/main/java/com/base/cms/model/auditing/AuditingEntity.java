package com.base.cms.model.auditing;

import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import com.base.cms.model.auditing.SoftDeletable;

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
public abstract class AuditingEntity implements SoftDeletable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    private Instant createTime;
    private UUID createBy;
    private Instant updateTime;
    private UUID updateBy;
    private Boolean isDelete = false;
    private Instant deleteTime;
    private UUID deleteBy;

    @Override
    public void setDeleted(Boolean deleted) {
        this.isDelete = deleted;
    }

    @Override
    public Boolean getIsDelete() {
        return this.isDelete;
    }
} 
