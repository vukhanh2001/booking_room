package com.base.cms.mapper;

import com.base.cms.dto.dictionaryItem.DictionaryItemRequest;
import com.base.cms.dto.dictionaryItem.DictionaryItemResponse;
import com.base.cms.model.DictionaryItem;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import java.util.List;
import org.springframework.data.domain.Page;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface DictionaryItemMapper extends BaseMapper<DictionaryItemRequest, DictionaryItem> {
    DictionaryItemResponse toResponse(DictionaryItem entity);
    List<DictionaryItemResponse> toResponseList(List<DictionaryItem> entityList);
    void updateFromRequest(DictionaryItemRequest request, @MappingTarget DictionaryItem entity);

    default Page<DictionaryItemResponse> mapPage(Page<DictionaryItem> entityPage) {
        return entityPage.map(this::toResponse);
    }
}
