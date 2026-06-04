package com.base.cms.controller;

import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.common.response.ApiResponse;
import com.base.cms.dto.dictionaryItem.DictionaryItemRequest;
import com.base.cms.dto.dictionaryItem.DictionaryItemResponse;
import com.base.cms.dto.dictionaryItem.DictionaryItemSearchDTO;
import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.service.IDictionaryItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/dictionary-items")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Dictionary Item API", description = "API để quản lý các mục con của từ điển")
public class DictionaryItemController {

    private final IDictionaryItemService dictionaryItemService;

    @Autowired
    public DictionaryItemController(IDictionaryItemService dictionaryItemService) {
        this.dictionaryItemService = dictionaryItemService;
    }

    @Operation(summary = "Tìm kiếm và phân trang các mục từ điển", description = "Tìm kiếm các mục từ điển với phân trang và bộ lọc. Trường 'dictType' là bắt buộc.")
    @PostMapping("/search")
    @PreAuthorize("hasAnyAuthority('dictionary:view', 'dictionary:manage')")
    public ResponseEntity<ApiResponse<PageResponse<DictionaryItemResponse>>> searchDictionaryItems(@Valid @RequestBody DictionaryItemSearchDTO searchDTO) {
        PageResponse<DictionaryItemResponse> results = dictionaryItemService.search(searchDTO);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @Operation(summary = "Lấy thông tin chi tiết của một mục từ điển theo ID", description = "Lấy chi tiết một mục từ điển bằng ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('dictionary:view', 'dictionary:manage')")
    public ResponseEntity<ApiResponse<DictionaryItemResponse>> getDictionaryItemById(@PathVariable UUID id) {
        DictionaryItemResponse dictionaryItem = dictionaryItemService.findById(id)
                .orElseThrow(() -> new BusinessException(MessageCode.DICTIONARY_ITEM_NOT_FOUND));
        return ResponseEntity.ok(ApiResponse.success(dictionaryItem));
    }

    @Operation(summary = "Tạo một mục từ điển mới", description = "Tạo một mục từ điển mới")
    @PostMapping
    @PreAuthorize("hasAnyAuthority('dictionary:create', 'dictionary:manage')")
    public ResponseEntity<ApiResponse<DictionaryItemResponse>> createDictionaryItem(@Valid @RequestBody DictionaryItemRequest request) {
        DictionaryItemResponse createdItem = dictionaryItemService.create(request);
        return ResponseEntity.ok(ApiResponse.success(createdItem));
    }

    @Operation(summary = "Cập nhật một mục từ điển đã có", description = "Cập nhật thông tin một mục từ điển đã có theo ID")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('dictionary:update', 'dictionary:manage')")
    public ResponseEntity<ApiResponse<DictionaryItemResponse>> updateDictionaryItem(@PathVariable UUID id, @Valid @RequestBody DictionaryItemRequest request) {
        DictionaryItemResponse updatedItem = dictionaryItemService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success(updatedItem));
    }

    @Operation(summary = "Xóa một mục từ điển", description = "Xóa một mục từ điển theo ID (xóa mềm)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('dictionary:delete', 'dictionary:manage')")
    public ResponseEntity<ApiResponse<Void>> deleteDictionaryItem(@PathVariable UUID id) {
        dictionaryItemService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @Operation(summary = "Xóa hàng loạt mục từ điển", description = "Xóa nhiều mục từ điển theo danh sách ID")
    @DeleteMapping("/batch-delete")
    @PreAuthorize("hasAnyAuthority('dictionary:delete', 'dictionary:manage')")
    public ResponseEntity<ApiResponse<Void>> deleteDictionaryItemsBatch(@RequestBody List<UUID> ids) {
        dictionaryItemService.deleteBatch(ids);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
