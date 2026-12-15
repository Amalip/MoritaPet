package com.moritasoft.morita_pet_crm_api.owners;

import java.time.Instant;

public record OwnerResponse(
    Long id,
    String fullName,
    String phoneNumber,
    String email,
    String notes,
    Instant createdAt,
    Instant lastVisited
) {
    public static OwnerResponse from(Owner owner) {
        return new OwnerResponse(
            owner.getId(),
            owner.getFullName(),
            owner.getPhoneNumber(),
            owner.getEmail(),
            owner.getNotes(),
            owner.getCreatedAt(),
            owner.getLastVisited()
        );
    }
}