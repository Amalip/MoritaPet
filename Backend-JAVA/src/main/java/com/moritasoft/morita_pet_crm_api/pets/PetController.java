package com.moritasoft.morita_pet_crm_api.pets;

import java.util.List;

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

    @GetMapping
    public List<PetResponse> findByOwner(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam Long ownerId) {
        return petService.findByOwner(user.companyId(), ownerId);
    }
}
