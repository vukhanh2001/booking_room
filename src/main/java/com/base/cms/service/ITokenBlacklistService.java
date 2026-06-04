package com.base.cms.service;


/**
 * Service quản lý danh sách các Token bị thu hồi (Blacklist) sau khi người dùng đăng xuất.
 */
public interface ITokenBlacklistService {

    /**
     * Thêm token vào danh sách đen.
     * @param token Nội dung JWT
     * @param expirationMs Thời gian còn lại cho đến khi hết hạn (mili giây)
     */
    void blacklistToken(String token, long expirationMs);

    /**
     * Kiểm tra token có nằm trong danh sách đen không.
     * @param token Nội dung JWT
     * @return true nếu đã bị thu hồi
     */
    boolean isBlacklisted(String token);
}
