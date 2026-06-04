package com.base.cms.common.dto.request;

import com.base.cms.common.constant.Direction;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

/**
 * DTO chứa thông tin cần thiết để cập nhật thứ tự sắp xếp và di chuyển menu
 */
@Setter
@Getter
public class SwapOrderRequest {

    /**
     * ID của menu cần cập nhật
     */
    @NotEmpty(message = "{SWAP_ORDER_SOURCE_ID_REQUIRED}")
    private UUID sourceId;

    /**
     * Thứ tự sắp xếp mới
     */
    private Integer sortOrder;


    /**
     * ID của menu đích để đổi chỗ (có thể null)
     */
    private UUID targetId;

    /**
     * Hướng di chuyển (UP hoặc DOWN)
     */
    private Direction direction;

    /**
     * Số bước di chuyển (mặc định 1)
     */
    private Integer steps;
}
