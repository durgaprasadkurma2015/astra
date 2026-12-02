
package com.astra.promotion.dto;

import com.astra.promotion.enums.DiscountType;
import com.astra.promotion.enums.PromotionScope;
import com.astra.promotion.enums.PromotionType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PromotionRequest(

        @NotBlank(message = "Promotion name is required")
        @Size(max = 150, message = "Promotion name cannot exceed 150 characters")
        String name,

        @Size(max = 500, message = "Description cannot exceed 500 characters")
        String description,

        @NotNull(message = "Promotion type is required")
        PromotionType promotionType,

        @Size(min = 3, max = 50, message = "Coupon code must contain 3 to 50 characters")
        @Pattern(
                regexp = "^[A-Za-z0-9_-]*$",
                message = "Coupon code can contain only letters, numbers, underscores and hyphens"
        )
        String code,

        @NotNull(message = "Discount type is required")
        DiscountType discountType,

        @NotNull(message = "Discount value is required")
        @DecimalMin(value = "0.01", message = "Discount value must be greater than zero")
        BigDecimal discountValue,

        @DecimalMin(value = "0.00", message = "Minimum order amount cannot be negative")
        BigDecimal minimumOrderAmount,

        @DecimalMin(value = "0.01", message = "Maximum discount amount must be greater than zero")
        BigDecimal maximumDiscountAmount,

        @NotNull(message = "Promotion scope is required")
        PromotionScope scope,

        @Size(max = 100, message = "Target reference cannot exceed 100 characters")
        String targetReference,

        @NotNull(message = "Promotion start date is required")
        LocalDateTime startsAt,

        @NotNull(message = "Promotion expiry date is required")
        LocalDateTime expiresAt,

        boolean active,

        @Positive(message = "Usage limit must be greater than zero")
        Integer usageLimit,

        @Positive(message = "Per-customer limit must be greater than zero")
        Integer perCustomerLimit

) {

    @AssertTrue(message = "Coupon promotions require a coupon code; automatic promotions must not have a coupon code")
    public boolean isPromotionCodeValid() {
        if (promotionType == null) {
            return true;
        }

        if (promotionType == PromotionType.COUPON) {
            return code != null && !code.isBlank();
        }

        return code == null || code.isBlank();
    }

    @AssertTrue(message = "Expiry date must be after the start date")
    public boolean isDateRangeValid() {
        if (startsAt == null || expiresAt == null) {
            return true;
        }

        return expiresAt.isAfter(startsAt);
    }

    @AssertTrue(message = "Percentage discount cannot exceed 100")
    public boolean isPercentageDiscountValid() {
        if (discountType != DiscountType.PERCENTAGE || discountValue == null) {
            return true;
        }

        return discountValue.compareTo(new BigDecimal("100")) <= 0;
    }
}
