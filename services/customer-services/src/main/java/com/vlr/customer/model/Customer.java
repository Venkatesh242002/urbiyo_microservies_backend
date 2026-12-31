package com.vlr.customer.model;


import com.vlr.enums.KycStatus;
import com.vlr.enums.Gender;
import jakarta.persistence.*;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "customers",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_customer_auth_user",
                        columnNames = "auth_user_id"
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    // =========================================
    // CUSTOMER IDENTITY
    // =========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ID received from Auth Service (UUIDv7)
    @Column(
            name = "auth_user_id",
            nullable = false,
            unique = true,
            updatable = false
    )
    private UUID authUserId;


    // =========================================
    // PERSONAL INFORMATION
    // =========================================

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String mobile;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", length = 30)
    private Gender gender;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "profile_image_url", length = 1000)
    private String profileImageUrl;


    // =========================================
    // KYC INFORMATION
    // =========================================

    @Column(
            name = "address_card_front_image_url",
            length = 1000
    )
    private String addressCardFrontImageUrl;

    @Column(
            name = "address_card_back_image_url",
            length = 1000
    )
    private String addressCardBackImageUrl;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "kyc_status",
            nullable = false,
            length = 30
    )
    @Builder.Default
    private KycStatus kycStatus = KycStatus.NOT_SUBMITTED;


    // =========================================
    // TIMESTAMPS
    // =========================================

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;


    // =========================================
    // JPA LIFECYCLE
    // =========================================

    @PrePersist
    protected void onCreate() {

        LocalDateTime now = LocalDateTime.now();

        createdAt = now;
        updatedAt = now;

        if (kycStatus == null) {
            kycStatus = KycStatus.NOT_SUBMITTED;
        }
    }

    @PreUpdate
    protected void onUpdate() {

        updatedAt = LocalDateTime.now();
    }
}