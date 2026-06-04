package com.base.cms.common.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO chung để biểu diễn dữ liệu dạng cây.
 * Mỗi đối tượng TreeData là một nút, chứa dữ liệu của nút đó (item)
 * và một danh sách các nút con (children).
 * @param <T> Kiểu dữ liệu của item trong nút (thường là entity hoặc DTO).
 */
@Data
@NoArgsConstructor
public class TreeData<T> {

    private T item;
    private List<TreeData<T>> children = new ArrayList<>();

    public TreeData(T item) {
        this.item = item;
    }
}
