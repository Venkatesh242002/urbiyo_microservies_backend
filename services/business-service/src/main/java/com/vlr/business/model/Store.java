package com.vlr.business.model;

import com.vlr.enums.BusinessVerificationStatus;
import com.vlr.enums.KycStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "stores",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_store_owner",
                        columnNames = "owner_id"
                )
        },
        indexes = {
                @Index(
                        name = "idx_store_owner",
                        columnList = "owner_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Store {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Auth Service user UUID
    @Column(name = "owner_id", nullable = false, updatable = false)
    private UUID ownerId;

    // Store information
    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Contact information
    @Column(length = 100)
    private String contactPersonName;

    @Column(nullable = false, length = 20)
    private String contactNumber;

    @Column(nullable = false, length = 254)
    private String email;

    // Store images
    @Column(length = 2048)
    private String bannerImageUrl;

    @Column(length = 2048)
    private String logoImageUrl;

    // KYC and verification
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private KycStatus kycStatus = KycStatus.NOT_SUBMITTED;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private BusinessVerificationStatus verificationStatus =
            BusinessVerificationStatus.PENDING;

    // Store activation
    @Column(nullable = false)
    private boolean active = false;

    // Timestamps
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}