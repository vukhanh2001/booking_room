package com.base.cms.controller;

import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.common.response.ApiResponse;
import com.base.cms.dto.dictionary.DictionaryRequest;
import com.base.cms.dto.dictionary.DictionaryResponse;
import com.base.cms.dto.dictionary.DictionarySearchDTO;
import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.service.IDictionaryService;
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

/**
 * REST Controller để quản lý các mục trong từ điển (Dictionary).
 */
@RestController
@RequestMapping("/dictionaries")
@Tag(name = "Dictionary API", description = "API để quản lý các mục từ điển")
@SecurityRequirement(name = "bearerAuth")
public class DictionaryController {

    private final IDictionaryService dictionaryService;

    @Autowired
    public DictionaryController(IDictionaryService dictionaryService) {
        this.dictionaryService = dictionaryService;
    }

    /**
     * Tìm kiếm và phân trang các mục từ điển.
     */
    @Operation(summary = "Tìm kiếm và phân trang các mục từ điển")
    @PostMapping("/search")
    @PreAuthorize("hasAnyAuthority('dictionary:view', 'dictionary:manage')")
    public ResponseEntity<ApiResponse<PageResponse<DictionaryResponse>>> searchDictionaries(@RequestBody DictionarySearchDTO searchDTO) {
        PageResponse<DictionaryResponse> results = dictionaryService.search(searchDTO);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    /**
     * Lấy thông tin chi tiết của một mục từ điển theo ID.
     */
    @Operation(summary = "Lấy thông tin chi tiết của một mục từ điển theo ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('dictionary:view', 'dictionary:manage')")
    public ResponseEntity<ApiResponse<DictionaryResponse>> getDictionaryById(@PathVariable UUID id) {
        DictionaryResponse dictionary = dictionaryService.findById(id)
                .orElseThrow(() -> new BusinessException(MessageCode.DICTIONARY_NOT_FOUND));

        return ResponseEntity.ok(ApiResponse.success(dictionary));
    }

    /**
     * Tạo một mục từ điển mới.
     */
    @Operation(summary = "Tạo một mục từ điển mới")
    @PostMapping
    @PreAuthorize("hasAnyAuthority('dictionary:create', 'dictionary:manage')")
    public ResponseEntity<ApiResponse<DictionaryResponse>> createDictionary(@Valid @RequestBody DictionaryRequest request) {
        DictionaryResponse createdDictionary = dictionaryService.create(request);

        return ResponseEntity.ok(ApiResponse.success(createdDictionary));
    }

    /**
     * Cập nhật thông tin một mục từ điển đã tồn tại.
     */
    @Operation(summary = "Cập nhật thông tin một mục từ điển đã tồn tại")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('dictionary:update', 'dictionary:manage')")
    public ResponseEntity<ApiResponse<DictionaryResponse>> updateDictionary(@PathVariable UUID id, @Valid @RequestBody DictionaryRequest request) {
        DictionaryResponse updatedDictionary = dictionaryService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success(updatedDictionary));
    }

    /**
     * Xóa một mục từ điển (xóa mềm).
     */
    @Operation(summary = "Xóa một mục từ điển")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('dictionary:delete', 'dictionary:manage')")
    public ResponseEntity<ApiResponse<Void>> deleteDictionary(@PathVariable UUID id) {
        dictionaryService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    /**
     * Xóa hàng loạt các mục từ điển.
     */
    @Operation(summary = "Xóa hàng loạt các mục từ điển")
    @DeleteMapping("/batch-delete")
    @PreAuthorize("hasAnyAuthority('dictionary:delete', 'dictionary:manage')")
    public ResponseEntity<ApiResponse<Void>> deleteDictionaries(@RequestBody List<UUID> ids) {
        dictionaryService.deleteBatch(ids);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
