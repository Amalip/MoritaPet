package com.moritasoft.morita_pet_crm_api.owners;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;

@RestController
@RequestMapping("/api/v1/owners")
public class OwnerController {

    private final OwnerService ownerService;

    public OwnerController(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OwnerResponse create(@Valid @RequestBody CreateOwnerRequest request) {
        return ownerService.createFromClinicVisit(request);
    }

    @GetMapping
    public List<OwnerResponse> findAll() {
        return ownerService.findAll();
    }

    @GetMapping(params = "phoneNumber")
    public OwnerResponse findByPhoneNumber(@RequestParam String phoneNumber) {
        return ownerService.findOwnerByPhoneNumber(phoneNumber);
    }

    @PutMapping("/{id}")
    public OwnerResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOwnerRequest request) {
        return ownerService.update(id, request);
    }

    @PatchMapping("/{id}/visit")
    public OwnerResponse markVisited(@PathVariable Long id) {
        return ownerService.markVisited(id);
    }
}