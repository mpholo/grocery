package com.mpholo.project.grocery.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * A cheap-product tip one user shares to the broadcast feed. A snapshot (not a
 * link to the sharer's Product) so it stays visible even if they change theirs.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Recommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String productName;
    private double price;
    private String store;
    @Column(length = 500)
    private String note;

    // Who shared it (id + a display-name snapshot) so the feed needs no join.
    private Long sharedByUserId;
    private String sharerName;

    private LocalDateTime createdDate;
}
