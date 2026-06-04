package com.base.cms.repository.custom;

import com.base.cms.model.Dictionary;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.List;
@NoRepositoryBean
public interface DictionaryRepositoryCustom {
    List<Dictionary> findByDictType(String dictType);
} 
