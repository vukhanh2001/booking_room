package com.base.cms.repository.irepository;

import com.base.cms.dto.dictionary.DictionarySearchDTO;
import com.base.cms.model.Dictionary;
import com.base.cms.repository.base.BaseRepository;
import com.base.cms.repository.base.BaseRepositoryCustom;
import com.base.cms.repository.custom.DictionaryRepositoryCustom;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DictionaryRepository extends BaseRepository<Dictionary, UUID>, BaseRepositoryCustom<Dictionary, DictionarySearchDTO>, DictionaryRepositoryCustom {
    Optional<Dictionary> findByName(String name);
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, UUID id);
}
