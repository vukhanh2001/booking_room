package com.base.cms.model.auditing;

import com.base.cms.common.security.SecurityUtils;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import java.time.Instant;
import java.util.UUID;

public class AuditingEntityListener {
    @PrePersist
    public void prePersist(AuditingEntity entity) {
        Instant now = Instant.now();
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        SecurityUtils.getCurrentUserLogin().ifPresent(userId -> {
            try {
                UUID id = UUID.fromString(userId);
                entity.setCreateBy(id);
                entity.setUpdateBy(id);
            } catch (IllegalArgumentException ignored) {
            }
        });
    }

    @PreUpdate
    public void preUpdate(AuditingEntity entity) {
        entity.setUpdateTime(Instant.now());
        SecurityUtils.getCurrentUserLogin().ifPresent(userId -> {
            try {
                entity.setUpdateBy(UUID.fromString(userId));
            } catch (IllegalArgumentException ignored) {
            }
        });
        if (Boolean.TRUE.equals(entity.getIsDelete())) {
            entity.setDeleteTime(Instant.now());
            SecurityUtils.getCurrentUserLogin().ifPresent(userId -> {
                try {
                    entity.setDeleteBy(UUID.fromString(userId));
                } catch (IllegalArgumentException ignored) {
                }
            });
        }
    }
}
