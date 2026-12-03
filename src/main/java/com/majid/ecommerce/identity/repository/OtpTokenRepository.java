package com.majid.ecommerce.identity.repository;

import com.majid.ecommerce.identity.OtpType;
import com.majid.ecommerce.identity.entity.OtpToken;
import org.flywaydb.core.internal.parser.TokenType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OtpTokenRepository extends JpaRepository<OtpToken,Long> {


    @Query("select  t from OtpToken t where " +
            "t.user.userId= :userId and t.tokenType= :type " +
            "and t.usedAt is null order by t.createdAt desc limit 1"
            )
    Optional<OtpToken> findUserUnUsedTokenBytype(@Param("userId") Long userId,@Param("type") OtpType type);

    @Query("select  t from OtpToken t where " +
            "t.user.userId= :userId and t.tokenType= :type " +
            " order by t.createdAt desc limit 1"
    )
    Optional<OtpToken> findUserLastestTokenByType(@Param("userId") Long userId,@Param("type") OtpType type);


    @Modifying
    @Query("""
           UPDATE OtpToken t SET t.usedAt = CURRENT_TIMESTAMP
           WHERE t.user.userId = :userId AND t.tokenType = :type AND t.usedAt IS NULL
           """)
    void invalidateAllActive(Long userId, OtpType type);

}
