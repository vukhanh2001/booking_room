package com.base.cms.common.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO chuyên dụng để chứa dữ liệu cho các thành phần UI dropdown dạng cây.
 * Mỗi đối tượng là một nút, chứa giá trị, nhãn và một danh sách các nút con.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TreeDropdownData {

    private Object id;

    private String label;

    private List<TreeDropdownData> children = new ArrayList<>();
}
