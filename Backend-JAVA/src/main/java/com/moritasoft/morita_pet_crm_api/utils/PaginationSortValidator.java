package com.moritasoft.morita_pet_crm_api.utils;

import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class PaginationSortValidator {

    public static final Set<String> OWNER_SORT_PROPERTIES =
            Set.of("createdAt", "fullName", "lastVisited");
    public static final Set<String> PET_SORT_PROPERTIES =
            Set.of("createdAt", "name", "species", "birthDate");
    public static final Set<String> USER_SORT_PROPERTIES =
            Set.of("createdAt", "fullName", "username", "role");

    private PaginationSortValidator() {
    }

    public static void validate(Pageable pageable, Set<String> allowedProperties) {
        for (Sort.Order order : pageable.getSort()) {
            if (!allowedProperties.contains(order.getProperty())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        ApiMessages.INVALID_SORT_PARAMETER);
            }
        }
    }
}
