package com.base.cms.common.util;

import org.springframework.lang.NonNull;

import java.util.UUID;

import static java.util.Objects.requireNonNull;

/**
 * Utility class cho các thao tác với UUID.
 * <p>
 * Các method ở đây trả về kiểu {@code @NonNull UUID}, giúp loại bỏ hoàn toàn
 * các warning "Null type safety: UUID needs unchecked conversion to @NonNull
 * UUID"
 * mà IDE (Eclipse/IntelliJ) báo khi dùng {@link UUID#fromString(String)} trực
 * tiếp.
 * </p>
 */
public final class UuidUtils {

    private UuidUtils() {
    }

    /**
     * Chuyển đổi String sang {@code @NonNull UUID}.
     *
     * @param uuidStr chuỗi UUID, không được null
     * @return UUID đã parse, không bao giờ null
     * @throws NullPointerException     nếu {@code uuidStr} là null
     * @throws IllegalArgumentException nếu chuỗi không đúng định dạng UUID
     */
    @NonNull
    @SuppressWarnings("null") // UUID.fromString() never returns null; JDK method lacks @NonNull annotation
    public static UUID fromString(@NonNull String uuidStr) {
        return requireNonNull(UUID.fromString(uuidStr));
    }

    /**
     * Chuyển đổi String sang UUID, trả về null nếu input là null.
     *
     * @param uuidStr chuỗi UUID, có thể null
     * @return UUID đã parse, hoặc null nếu input là null
     * @throws IllegalArgumentException nếu chuỗi khác null nhưng không đúng định
     *                                  dạng UUID
     */
    public static UUID fromStringOrNull(String uuidStr) {
        if (uuidStr == null)
            return null;
        return UUID.fromString(uuidStr);
    }
}
