package com.base.cms.repository.redis;

import com.base.cms.model.TokenFirebase;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TokenFirebaseRepository extends CrudRepository<TokenFirebase, String> {
    boolean existsByToken(String token);
    void deleteByToken(String token);
    Optional<TokenFirebase> findByToken(String token);
}
