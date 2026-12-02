
package com.astra.promotion.service;




import jakarta.transaction.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.astra.promotion.dto.PromotionRequest;
import com.astra.promotion.dto.PromotionResponse;
import com.astra.promotion.entity.Promotion;
import com.astra.promotion.enums.PromotionScope;
import com.astra.promotion.enums.PromotionType;
import com.astra.promotion.repository.PromotionRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class PromotionService {

    private final PromotionRepository promotionRepository;

    public PromotionService(PromotionRepository promotionRepository) {
        this.promotionRepository = promotionRepository;
    }

    // CREATE PROMOTION
    public PromotionResponse createPromotion(PromotionRequest request) {

        validatePromotionRequest(request, null);

        Promotion promotion = new Promotion();

        mapRequestToEntity(request, promotion);

        promotion.setUsageCount(0);

        Promotion savedPromotion = promotionRepository.save(promotion);

        return mapToResponse(savedPromotion);
    }

    // GET ALL PROMOTIONS
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<PromotionResponse> getAllPromotions() {

        return promotionRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET PROMOTION BY ID
    @Transactional(Transactional.TxType.SUPPORTS)
    public PromotionResponse getPromotionById(Long id) {

        Promotion promotion = findPromotionById(id);

        return mapToResponse(promotion);
    }

    // UPDATE PROMOTION
    public PromotionResponse updatePromotion(
            Long id,
            PromotionRequest request
    ) {

        Promotion promotion = findPromotionById(id);

        validatePromotionRequest(request, id);

        mapRequestToEntity(request, promotion);

        Promotion updatedPromotion = promotionRepository.save(promotion);

        return mapToResponse(updatedPromotion);
    }

    // DELETE PROMOTION
    public void deletePromotion(Long id) {

        Promotion promotion = findPromotionById(id);

        promotionRepository.delete(promotion);
    }

    // GET ACTIVE PROMOTIONS
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<PromotionResponse> getActivePromotions() {

        LocalDateTime now = LocalDateTime.now();

        return promotionRepository
                .findByActiveTrueAndStartsAtLessThanEqualAndExpiresAtGreaterThanEqual(
                        now,
                        now
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // FIND PROMOTION OR THROW 404
    private Promotion findPromotionById(Long id) {

        return promotionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Promotion not found with ID: " + id
                ));
    }

    // BUSINESS VALIDATION
    private void validatePromotionRequest(
            PromotionRequest request,
            Long currentPromotionId
    ) {

        if (request.promotionType() == PromotionType.COUPON) {

            String normalizedCode = request.code().trim().toUpperCase();

            promotionRepository.findByCodeIgnoreCase(normalizedCode)
                    .ifPresent(existingPromotion -> {

                        if (!existingPromotion.getId().equals(currentPromotionId)) {
                            throw new ResponseStatusException(
                                    HttpStatus.CONFLICT,
                                    "Coupon code already exists: " + normalizedCode
                            );
                        }
                    });
        }

        if (request.scope() == PromotionScope.PRODUCT
                || request.scope() == PromotionScope.CATEGORY) {

            if (request.targetReference() == null
                    || request.targetReference().isBlank()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Target reference is required for PRODUCT and CATEGORY promotions"
                );
            }
        }
    }

    // REQUEST DTO TO ENTITY
    private void mapRequestToEntity(
            PromotionRequest request,
            Promotion promotion
    ) {

        promotion.setName(request.name().trim());
        promotion.setDescription(request.description());
        promotion.setPromotionType(request.promotionType());

        // Normalize coupon codes
        if (request.promotionType() == PromotionType.COUPON) {
            promotion.setCode(request.code().trim().toUpperCase());
        } else {
            promotion.setCode(null);
        }

        promotion.setDiscountType(request.discountType());
        promotion.setDiscountValue(request.discountValue());
        promotion.setMinimumOrderAmount(request.minimumOrderAmount());
        promotion.setMaximumDiscountAmount(request.maximumDiscountAmount());

        promotion.setScope(request.scope());
        promotion.setTargetReference(request.targetReference());

        promotion.setStartsAt(request.startsAt());
        promotion.setExpiresAt(request.expiresAt());

        promotion.setActive(request.active());

        promotion.setUsageLimit(request.usageLimit());
        promotion.setPerCustomerLimit(request.perCustomerLimit());
    }

    // ENTITY TO RESPONSE DTO
    private PromotionResponse mapToResponse(Promotion promotion) {

        return new PromotionResponse(
                promotion.getId(),
                promotion.getName(),
                promotion.getDescription(),
                promotion.getPromotionType(),
                promotion.getCode(),
                promotion.getDiscountType(),
                promotion.getDiscountValue(),
                promotion.getMinimumOrderAmount(),
                promotion.getMaximumDiscountAmount(),
                promotion.getScope(),
                promotion.getTargetReference(),
                promotion.getStartsAt(),
                promotion.getExpiresAt(),
                promotion.getActive(),
                promotion.getUsageLimit(),
                promotion.getUsageCount(),
                promotion.getPerCustomerLimit(),
                promotion.getCreatedAt(),
                promotion.getUpdatedAt()
        );
    }
}
