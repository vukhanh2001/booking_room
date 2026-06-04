package com.base.cms.common.service;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import java.util.List;
import java.util.UUID;

/**
 * Event dùng để thông báo cần xóa cache liên quan đến user.
 * Có thể truyền 1 userId hoặc danh sách userId.
 */
@Getter
public class UserCacheEvictEvent extends ApplicationEvent {
    private final List<UUID> userIds;

    /**
     * Khởi tạo event với danh sách userId cần xóa cache.
     * @param source Nguồn phát event (thường là service)
     * @param userIds Danh sách userId cần xóa cache
     */
    public UserCacheEvictEvent(Object source, List<UUID> userIds) {
        super(source);
        this.userIds = userIds;
    }

}
