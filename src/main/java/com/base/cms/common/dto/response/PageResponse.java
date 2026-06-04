package com.base.cms.common.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Một DTO ổn định để trả về dữ liệu phân trang, thay thế cho việc serialize trực tiếp Page object.
 * Cung cấp một cấu trúc JSON nhất quán cho client.
 * @param <T> Kiểu dữ liệu của nội dung trang.
 */
@Getter
public class PageResponse<T> {

    private final List<T> content;

    @JsonProperty("pageNumber")
    private final int pageNumber;

    @JsonProperty("pageSize")
    private final int pageSize;

    @JsonProperty("totalElements")
    private final long totalElements;

    @JsonProperty("totalPages")
    private final int totalPages;

    /**
     * Constructor để chuyển đổi từ một đối tượng Page của Spring Data.
     * @param page Đối tượng Page gốc.
     */
    public PageResponse(Page<T> page) {
        this.content = page.getContent();
        this.pageNumber = page.getNumber(); // Page của Spring là 0-indexed
        this.pageSize = page.getSize();
        this.totalElements = page.getTotalElements();
        this.totalPages = page.getTotalPages();

    }
}
