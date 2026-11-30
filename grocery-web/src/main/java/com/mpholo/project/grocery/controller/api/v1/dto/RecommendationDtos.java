package com.mpholo.project.grocery.controller.api.v1.dto;

import com.mpholo.project.grocery.domain.Recommendation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

/** Request/response bodies for /api/recommendations. */
public final class RecommendationDtos {

    private RecommendationDtos() {}

    @Data
    public static class ShareRequest {
        @NotBlank
        private String productName;
        private double price;
        @NotBlank
        private String store;
        private String note;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RecommendationResponse {
        private Integer id;
        private String productName;
        private double price;
        private String store;
        private String note;
        private String sharedBy;
        private LocalDateTime createdDate;

        public static RecommendationResponse from(Recommendation r) {
            return new RecommendationResponse(r.getId(), r.getProductName(), r.getPrice(),
                    r.getStore(), r.getNote(), r.getSharerName(), r.getCreatedDate());
        }
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PreferencesResponse {
        private boolean receiveRecommendations;
    }
}
