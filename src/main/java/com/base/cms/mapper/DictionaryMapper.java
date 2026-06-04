package com.base.cms.mapper;

import com.base.cms.dto.dictionary.DictionaryRequest;
import com.base.cms.dto.dictionary.DictionaryResponse;
import com.base.cms.model.Dictionary;
import org.mapstruct.BeanMapping;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface DictionaryMapper extends BaseMapper<DictionaryRequest, Dictionary> {
    Dictionary map(DictionaryRequest source, @Context Map<String, Object> context);
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void update(DictionaryRequest source, @MappingTarget Dictionary target, @Context Map<String, Object> context);
    DictionaryResponse toResponse(Dictionary entity, @Context Map<String, Object> context);
    List<DictionaryResponse> toResponseList(List<Dictionary> entityList, @Context Map<String, Object> context);

    default Page<DictionaryResponse> mapPage(Page<Dictionary> entityPage, Map<String, Object> context) {
        return entityPage.map(entity -> toResponse(entity, context));
    }
}
