package com.moritasoft.morita_pet_crm_api.owners;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.moritasoft.morita_pet_crm_api.auth.AuthenticatedUser;
import com.moritasoft.morita_pet_crm_api.utils.ApiEndpoints;
import com.moritasoft.morita_pet_crm_api.utils.PagedResponse;
import com.moritasoft.morita_pet_crm_api.utils.PaginationConstants;

import jakarta.validation.Valid;

@RestController
@RequestMapping(ApiEndpoints.OWNERS)
public class OwnerController {

    private final OwnerService ownerService;

    public OwnerController(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OwnerResponse create(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody CreateOwnerRequest request) {
        return ownerService.createFromClinicVisit(user.companyId(), request);
    }

    @GetMapping
    public PagedResponse<OwnerResponse> findAll(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @PageableDefault(
                    size = PaginationConstants.DEFAULT_PAGE_SIZE,
                    sort = PaginationConstants.CREATED_AT_SORT,
                    direction = Sort.Direction.DESC) Pageable pageable) {
        return ownerService.findAll(currentUser.companyId(), pageable);
    }

    @GetMapping(params = ApiEndpoints.PHONE_NUMBER_PARAM)
    public OwnerResponse findByPhoneNumber(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(ApiEndpoints.PHONE_NUMBER_PARAM) String phoneNumber) {
        return ownerService.findByPhoneNumber(user.companyId(), phoneNumber);
    }

    @PutMapping(ApiEndpoints.OWNER_BY_ID)
    public OwnerResponse update(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id,
            @Valid @RequestBody UpdateOwnerRequest request) {
        return ownerService.update(user.companyId(), id, request);
    }

    @PatchMapping(ApiEndpoints.OWNER_VISIT)
    public OwnerResponse markVisited(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id) {
        return ownerService.markVisited(user.companyId(), id);
    }
}
