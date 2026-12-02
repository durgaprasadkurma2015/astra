
package com.astra.promotion.controller;

import com.astra.promotion.dto.PromotionRequest;
import com.astra.promotion.dto.PromotionResponse;
import com.astra.promotion.service.PromotionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/promotions")
public class PromotionController {

    private final PromotionService promotionService;

    public PromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    // CREATE PROMOTION
    @PostMapping
    public ResponseEntity<PromotionResponse> createPromotion(
            @Valid @RequestBody PromotionRequest request) {

        PromotionResponse response =
                promotionService.createPromotion(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET ALL PROMOTIONS
    @GetMapping
    public ResponseEntity<List<PromotionResponse>> getAllPromotions() {

        return ResponseEntity.ok(
                promotionService.getAllPromotions()
        );
    }

    // GET ACTIVE PROMOTIONS
    @GetMapping("/active")
    public ResponseEntity<List<PromotionResponse>> getActivePromotions() {

        return ResponseEntity.ok(
                promotionService.getActivePromotions()
        );
    }

    // GET PROMOTION BY ID
    @GetMapping("/{id}")
    public ResponseEntity<PromotionResponse> getPromotionById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                promotionService.getPromotionById(id)
        );
    }

    // UPDATE PROMOTION
    @PutMapping("/{id}")
    public ResponseEntity<PromotionResponse> updatePromotion(
            @PathVariable Long id,
            @Valid @RequestBody PromotionRequest request) {

        return ResponseEntity.ok(
                promotionService.updatePromotion(id, request)
        );
    }

    // DELETE PROMOTION
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePromotion(
            @PathVariable Long id) {

        promotionService.deletePromotion(id);

        return ResponseEntity.noContent().build();
    }
}
