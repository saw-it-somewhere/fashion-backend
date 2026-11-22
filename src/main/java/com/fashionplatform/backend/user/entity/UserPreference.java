package com.fashionplatform.backend.user.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "user_preferences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(length = 30)
    private String gender; // MALE, FEMALE, UNISEX

    @Builder.Default
    @Column(name = "size_system", length = 10)
    private String sizeSystem = "EU"; // EU, US, UK

    @Column(name = "top_size", length = 20)
    private String topSize;

    @Column(name = "bottom_size", length = 20)
    private String bottomSize;

    @Column(name = "shoe_size", length = 20)
    private String shoeSize;

    @Column(name = "preferred_styles", columnDefinition = "text[]")
    private List<String> preferredStyles;

    @Column(name = "favorite_colors", columnDefinition = "text[]")
    private List<String> favoriteColors;

    @Column(name = "price_tier", length = 30)
    private String priceTier; // BUDGET, MID_RANGE, LUXURY

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}