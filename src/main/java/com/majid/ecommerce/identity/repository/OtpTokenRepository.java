package com.majid.ecommerce.identity.repository;

import com.majid.ecommerce.identity.dto.OtpType;
import com.majid.ecommerce.identity.entity.OtpToken;
import com.majid.ecommerce.identity.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.Optional;

public interface OtpTokenRepository extends JpaRepository<OtpToken,Long> {



    @Query("select  t from OtpToken t where " +
            "t.user.userId= :userId and t.tokenType= :type " +
            " order by t.createdAt desc limit 1"
    )
    Optional<OtpToken> findUserLastestTokenByType(@Param("userId") Long userId,@Param("type") OtpType type);


    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
       UPDATE OtpToken t SET t.usedAt = :now
       WHERE t.user.userId = :userId AND t.tokenType = :type AND t.usedAt IS NULL
       """)
    void invalidateActiveOtps(@Param("userId") Long userId,
                              @Param("type") OtpType type,
                              @Param("now") OffsetDateTime now);
    Long user(User user);
}
