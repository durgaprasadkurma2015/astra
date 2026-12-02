CREATE TABLE promotions (

    id BIGINT NOT NULL AUTO_INCREMENT,

    name VARCHAR(100) NOT NULL,

    description VARCHAR(255),

    promotion_type VARCHAR(20) NOT NULL,

    code VARCHAR(50),

    discount_type VARCHAR(20) NOT NULL,

    discount_value DECIMAL(12,2) NOT NULL,

    minimum_order_amount DECIMAL(12,2)
        NOT NULL DEFAULT 0.00,

    maximum_discount_amount DECIMAL(12,2),

    scope VARCHAR(20) NOT NULL,

    target_reference VARCHAR(100),

    starts_at DATETIME NOT NULL,

    expires_at DATETIME NOT NULL,

    active BOOLEAN NOT NULL DEFAULT TRUE,

    usage_limit INT,

    usage_count INT NOT NULL DEFAULT 0,

    per_customer_limit INT,

    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),

    CONSTRAINT uk_promotions_code UNIQUE (code),

    CONSTRAINT chk_promotion_type
        CHECK (promotion_type IN ('COUPON', 'AUTOMATIC')),

    CONSTRAINT chk_discount_type
        CHECK (discount_type IN ('PERCENTAGE', 'FIXED')),

    CONSTRAINT chk_promotion_scope
        CHECK (scope IN ('ORDER', 'PRODUCT', 'CATEGORY')),

    CONSTRAINT chk_discount_value
        CHECK (discount_value > 0),

    CONSTRAINT chk_percentage_limit
        CHECK (
            discount_type <> 'PERCENTAGE'
            OR discount_value <= 100
        ),

    CONSTRAINT chk_promotion_dates
        CHECK (expires_at > starts_at),

    CONSTRAINT chk_promotion_code
        CHECK (
            (promotion_type = 'COUPON' AND code IS NOT NULL)
            OR
            (promotion_type = 'AUTOMATIC' AND code IS NULL)
        ),

    CONSTRAINT chk_promotion_target
        CHECK (
            (scope = 'ORDER' AND target_reference IS NULL)
            OR
            (scope IN ('PRODUCT', 'CATEGORY')
                AND target_reference IS NOT NULL)
        )

);