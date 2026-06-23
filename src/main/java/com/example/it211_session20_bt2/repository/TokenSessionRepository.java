package com.example.it211_session20_bt2.repository;

import com.example.it211_session20_bt2.entity.TokenSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TokenSessionRepository extends JpaRepository<TokenSession, Long> {

    Optional<TokenSession> findByTokenValue(String tokenValue);

    @Query("SELECT t FROM TokenSession t WHERE t.account.id = :accountId AND (t.revoked = false OR t.expired = false)")
    List<TokenSession> findAllActiveTokensByAccountId(Long accountId);
}
