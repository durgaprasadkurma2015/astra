
package com.astra.promotion.repository;

import com.astra.promotion.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    // Find promotion using coupon code
    Optional<Promotion> findByCodeIgnoreCase(String code);

    // Check whether coupon code already exists
    boolean existsByCodeIgnoreCase(String code);

    // Get all active promotions
    List<Promotion> findByActiveTrue();

    // Get active promotions within their validity period
    List<Promotion> findByActiveTrueAndStartsAtLessThanEqualAndExpiresAtGreaterThanEqual(
            LocalDateTime currentTime,
            LocalDateTime currentTimeForExpiry
    );

    // Get promotions by type and active status
    List<Promotion> findByPromotionTypeAndActiveTrue(
            com.astra.promotion.enums.PromotionType promotionType
    );
}
