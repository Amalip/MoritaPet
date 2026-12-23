package com.moritasoft.morita_pet_crm_api.auth;

import com.moritasoft.morita_pet_crm_api.companies.Company;

public record CompanySummaryResponse(
        Long id,
        String name,
        String slug,
        String logoUrl,
        String primaryColor,
        String secondaryColor) {

    public static CompanySummaryResponse from(Company company) {
        return new CompanySummaryResponse(
                company.getId(),
                company.getName(),
                company.getSlug(),
                company.getLogo(),
                company.getPrimaryColor(),
                company.getSecondaryColor());
    }
}
