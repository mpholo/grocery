package com.mpholo.project.grocery.controller.api.v1;

import com.mpholo.project.grocery.controller.api.v1.dto.RecommendationDtos.PreferencesResponse;
import com.mpholo.project.grocery.controller.api.v1.dto.RecommendationDtos.RecommendationResponse;
import com.mpholo.project.grocery.controller.api.v1.dto.RecommendationDtos.ShareRequest;
import com.mpholo.project.grocery.model.ProductDTO;
import com.mpholo.project.grocery.service.RecommendationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Shared product recommendations (JWT-protected, under /api). Users broadcast a
 * cheap-product tip; opted-in users see the feed and can add a tip to their own
 * products. The receive toggle is the opt-in/out control.
 */
@RestController
@RequestMapping("/api/recommendations")
public class RecommendationRestController {

    private final RecommendationService recommendationService;

    public RecommendationRestController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecommendationResponse share(@Valid @RequestBody ShareRequest req) {
        return RecommendationResponse.from(
                recommendationService.share(req.getProductName(), req.getPrice(), req.getStore(), req.getNote()));
    }

    @GetMapping
    public List<RecommendationResponse> feed() {
        return recommendationService.feed().stream()
                .map(RecommendationResponse::from)
                .collect(Collectors.toList());
    }

    @PostMapping("/{id}/add-to-products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDTO addToMyProducts(@PathVariable Integer id) {
        return recommendationService.addToMyProducts(id);
    }

    @GetMapping("/preferences")
    public PreferencesResponse preferences() {
        return new PreferencesResponse(recommendationService.isReceiving());
    }

    @PutMapping("/preferences")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setPreferences(@RequestParam("receive") boolean receive) {
        recommendationService.setReceiving(receive);
    }
}
