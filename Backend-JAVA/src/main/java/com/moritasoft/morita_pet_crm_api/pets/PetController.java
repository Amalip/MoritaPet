package com.moritasoft.morita_pet_crm_api.pets;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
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
@RequestMapping(ApiEndpoints.PETS)
public class PetController {

    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PetResponse create(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody CreatePetRequest request) {
        return petService.create(user.companyId(), request);
    }

    @PutMapping(ApiEndpoints.PET_BY_ID)
    public PetResponse update(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id,
            @Valid @RequestBody UpdatePetRequest request) {
        return petService.update(user.companyId(), id, request);
    }

    @GetMapping(ApiEndpoints.PET_BY_ID)
    public PetResponse findById(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id) {
        return petService.findById(user.companyId(), id);
    }

    @GetMapping(params = ApiEndpoints.OWNER_ID_PARAM)
    public PagedResponse<PetResponse> findByOwner(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(ApiEndpoints.OWNER_ID_PARAM) Long ownerId,
            @PageableDefault(
                    size = PaginationConstants.DEFAULT_PAGE_SIZE,
                    sort = PaginationConstants.CREATED_AT_SORT,
                    direction = Sort.Direction.DESC) Pageable pageable) {
        return petService.findByOwner(user.companyId(), ownerId, pageable);
    }

    @GetMapping
    public PagedResponse<PetResponse> findAll(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PageableDefault(
                    size = PaginationConstants.DEFAULT_PAGE_SIZE,
                    sort = PaginationConstants.CREATED_AT_SORT,
                    direction = Sort.Direction.DESC) Pageable pageable) {
        return petService.findAll(user.companyId(), pageable);
    }
}
