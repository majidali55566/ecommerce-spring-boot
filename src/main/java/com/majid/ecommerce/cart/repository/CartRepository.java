package com.majid.ecommerce.cart.repository;

import com.majid.ecommerce.cart.entity.Cart;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    @Query("""
        select c from Cart c
        where c.userId = :userId
          and c.status = com.majid.ecommerce.cart.dto.CartStatus.ACTIVE
    """)
    Optional<Cart> findActiveByUserId(@Param("userId") Long userId);

    @Query("""
        select c from Cart c
        where c.guestToken = :guestToken
          and c.status = com.majid.ecommerce.cart.dto.CartStatus.ACTIVE
    """)
    Optional<Cart> findActiveByGuestToken(@Param("guestToken") String guestToken);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            Select c from Cart c 
                        where c.guestToken= :guestToken
                        and c.status='ACTIVE'
            """)
    Optional<Cart> findActiveByGuestTokenForUpdate(@Param("guestToken")String guestToken);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            Select c from Cart c 
                        where c.userId= :userId
                         and c.status='ACTIVE'
            """)
    Optional<Cart> findActiveByUserIdForUpdate(@Param("userId")Long userId);
}
