package com.base.cms.model.auditing;

/**
 * Interface đánh dấu entity hỗ trợ soft delete (xóa mềm).
 */
public interface SoftDeletable {
    Boolean getIsDelete();
    void setDeleted(Boolean deleted);
} 
