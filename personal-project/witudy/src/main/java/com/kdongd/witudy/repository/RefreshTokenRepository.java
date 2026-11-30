package com.kdongd.witudy.repository;

import com.kdongd.witudy.domain.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    Optional<RefreshToken> findByMemberId(Long memberId);

    @Modifying
    @Query("delete from RefreshToken rt where rt.member.id = :memberId")
    void deleteByMemberId(@Param("memberId") Long memberId);
}
