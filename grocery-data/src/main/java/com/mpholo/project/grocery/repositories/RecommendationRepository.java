package com.mpholo.project.grocery.repositories;

import com.mpholo.project.grocery.domain.Recommendation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecommendationRepository extends JpaRepository<Recommendation, Integer> {

    // Most recent first; the feed caps at a reasonable number.
    List<Recommendation> findTop100ByOrderByCreatedDateDesc();
}
