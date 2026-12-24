package com.moritasoft.morita_pet_crm_api.utils;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PaginationSortValidatorTest {

    @Test
    void allowedSortProperties_shouldMatchResourceContracts() {
        assertThat(PaginationSortValidator.OWNER_SORT_PROPERTIES)
                .containsExactlyInAnyOrder("createdAt", "fullName", "lastVisited");
        assertThat(PaginationSortValidator.PET_SORT_PROPERTIES)
                .containsExactlyInAnyOrder("createdAt", "name", "species", "birthDate");
        assertThat(PaginationSortValidator.USER_SORT_PROPERTIES)
                .containsExactlyInAnyOrder("createdAt", "fullName", "username", "role");
    }
}
