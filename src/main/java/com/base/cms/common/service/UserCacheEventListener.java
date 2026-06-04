package com.base.cms.common.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * Lắng nghe các event xóa cache user và thực hiện xóa cache tương ứng.
 */
@Component
public class UserCacheEventListener implements ApplicationListener<UserCacheEvictEvent> {

    /**
     * Khi nhận được event, tiến hành xóa cache userInfo, roles, permissions, menus cho các userId liên quan.
     * @param event Event chứa danh sách userId cần xóa cache
     */
    @Override
    public void onApplicationEvent(UserCacheEvictEvent event) {
        List<UUID> userIds = event.getUserIds();
        if (userIds == null || userIds.isEmpty()) return;
        for (UUID userId : userIds) {
            // Xóa cache userInfo
            evictUserInfo(userId);
            // Xóa cache roles
            evictRoles(userId);
            // Xóa cache permissions
            evictPermissions(userId);
            // Xóa cache menus
            evictMenus(userId);
        }
    }

    /**
     * Evicts all caches related to a specific user.
     * The @Caching annotation groups multiple cache operations.
     * @param userId The ID of the user whose caches need to be evicted.
     */
    @Caching(evict = {
            @CacheEvict(value = "userInfo", key = "#userId"),
            @CacheEvict(value = "roles", key = "#userId"),
            @CacheEvict(value = "permissions", key = "#userId"),
            @CacheEvict(value = "menus", key = "#userId")
    })
    public void evictAllUserCaches(UUID userId) {
        // This method's body can be empty.
        // The annotations handle the cache eviction logic.
    }
    /**
     * Xóa cache userInfo cho userId
     */
    @CacheEvict(value = "userInfo", key = "#userId")
    public void evictUserInfo(UUID userId) {}

    /**
     * Xóa cache roles cho userId
     */
    @CacheEvict(value = "roles", key = "#userId")
    public void evictRoles(UUID userId) {}

    /**
     * Xóa cache permissions cho userId
     */
    @CacheEvict(value = "permissions", key = "#userId")
    public void evictPermissions(UUID userId) {}

    /**
     * Xóa cache menus cho userId
     */
    @CacheEvict(value = "menus", key = "#userId")
    public void evictMenus(UUID userId) {}
} 
