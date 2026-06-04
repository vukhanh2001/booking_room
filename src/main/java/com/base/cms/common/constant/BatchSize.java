package com.base.cms.common.constant;

import lombok.Getter;

/**
 * Định nghĩa các kích thước batch tiêu chuẩn để sử dụng trong các hoạt động xử lý hàng loạt,
 * chẳng hạn như các câu lệnh IN trong truy vấn cơ sở dữ liệu hoặc lưu dữ liệu hàng loạt.
 * Việc sử dụng enum này giúp đảm bảo tính nhất quán và dễ dàng quản lý cấu hình trong toàn bộ ứng dụng.
 */
@Getter
public enum BatchSize {

    /**
     * Kích thước nhỏ, phù hợp cho các hoạt động không quá lớn hoặc cần phản hồi nhanh.
     */
    SMALL(100),

    /**
     * Kích thước trung bình, một lựa chọn cân bằng tốt cho hầu hết các trường hợp sử dụng.
     * Thường được dùng làm mặc định.
     */
    MEDIUM(500),

    /**
     * Kích thước lớn, dành cho các hoạt động xử lý dữ liệu lớn, nơi hiệu suất
     * của việc giảm số lượng các chuyến đi đến cơ sở dữ liệu là quan trọng nhất.
     */
    LARGE(1000);

    /**
     * -- GETTER --
     *  Lấy giá trị số nguyên của kích thước batch.
     *
     * @return giá trị int của kích thước batch.
     */
    private final int value;

    /**
     * Constructor để gán một giá trị số nguyên cho mỗi hằng số enum.
     * @param value Kích thước của batch.
     */
    BatchSize(int value) {
        this.value = value;
    }

}
