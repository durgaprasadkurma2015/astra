
package com.astra.promotion.dto;

import com.astra.promotion.enums.DiscountType;
import com.astra.promotion.enums.PromotionScope;
import com.astra.promotion.enums.PromotionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PromotionResponse(

        Long id,

        String name,

        String description,

        PromotionType promotionType,

        String code,

        DiscountType discountType,

        BigDecimal discountValue,

        BigDecimal minimumOrderAmount,

        BigDecimal maximumDiscountAmount,

        PromotionScope scope,

        String targetReference,

        LocalDateTime startsAt,

        LocalDateTime expiresAt,

        boolean active,

        Integer usageLimit,

        Integer usageCount,

        Integer perCustomerLimit,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}
