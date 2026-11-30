package com.mpholo.project.grocery.service;

import com.mpholo.project.grocery.domain.Recommendation;
import com.mpholo.project.grocery.model.ProductDTO;
import com.mpholo.project.grocery.repositories.RecommendationRepository;
import com.mpholo.project.grocery.security.domain.User;
import com.mpholo.project.grocery.security.repositories.UserRepository;
import com.mpholo.project.grocery.security.service.CurrentUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Shared cheap-product recommendations: users broadcast a tip, and users who
 * have opted in (the default) see a feed of everyone else's tips and can add a
 * tip to their own product catalogue.
 */
@Service
public class RecommendationService {

    private final RecommendationRepository recommendationRepository;
    private final CurrentUserService currentUserService;
    private final UserRepository userRepository;
    private final ProductService productService;

    public RecommendationService(RecommendationRepository recommendationRepository,
                                 CurrentUserService currentUserService,
                                 UserRepository userRepository,
                                 ProductService productService) {
        this.recommendationRepository = recommendationRepository;
        this.currentUserService = currentUserService;
        this.userRepository = userRepository;
        this.productService = productService;
    }

    @Transactional
    public Recommendation share(String productName, double price, String store, String note) {
        if (productName == null || productName.isBlank()) {
            throw new ResourceNotFoundException("Product name is required");
        }
        User user = currentUserService.requireCurrentUser();
        Recommendation r = new Recommendation();
        r.setProductName(productName.trim());
        r.setPrice(price);
        r.setStore(store == null ? null : store.trim());
        r.setNote(note == null ? null : note.trim());
        r.setSharedByUserId(user.getUserId());
        r.setSharerName(displayName(user));
        r.setCreatedDate(LocalDateTime.now());
        return recommendationRepository.save(r);
    }

    /** The feed of other users' tips — empty if the current user has opted out. */
    public List<Recommendation> feed() {
        User user = currentUserService.requireCurrentUser();
        if (!user.isReceiveRecommendations()) {
            return Collections.emptyList();
        }
        return recommendationRepository.findTop100ByOrderByCreatedDateDesc().stream()
                .filter(r -> !user.getUserId().equals(r.getSharedByUserId()))
                .collect(Collectors.toList());
    }

    public boolean isReceiving() {
        return currentUserService.requireCurrentUser().isReceiveRecommendations();
    }

    @Transactional
    public void setReceiving(boolean receive) {
        User user = currentUserService.requireCurrentUser();
        user.setReceiveRecommendations(receive);
        userRepository.save(user);
    }

    /** Copy a recommended tip into the current user's own product catalogue. */
    @Transactional
    public ProductDTO addToMyProducts(Integer recommendationId) {
        Recommendation r = recommendationRepository.findById(recommendationId)
                .orElseThrow(ResourceNotFoundException::new);
        ProductDTO dto = new ProductDTO();
        dto.setProductName(r.getProductName());
        dto.setProductPrice(r.getPrice());
        dto.setProductDescription(describe(r));
        return productService.save(dto); // stamps the current user as owner
    }

    private String describe(Recommendation r) {
        StringBuilder sb = new StringBuilder();
        if (r.getStore() != null && !r.getStore().isBlank()) {
            sb.append("At ").append(r.getStore());
        }
        if (r.getNote() != null && !r.getNote().isBlank()) {
            if (sb.length() > 0) sb.append(" — ");
            sb.append(r.getNote());
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    private String displayName(User user) {
        String name = ((user.getFirstName() == null ? "" : user.getFirstName()) + " "
                + (user.getLastName() == null ? "" : user.getLastName())).trim();
        return name.isEmpty() ? user.getUsername() : name;
    }
}
