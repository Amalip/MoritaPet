package com.moritasoft.morita_pet_crm_api.pets;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pets")
public class PetController {

    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PetResponse create(@Valid @RequestBody CreatePetRequest request) {
        return petService.create(request);
    }

    @PutMapping("/{id}")
    public PetResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePetRequest request) {
        return petService.update(id, request);
    }

    @GetMapping("/{id}")
    public PetResponse findById(@PathVariable Long id) {
        return petService.findById(id);
    }

    @GetMapping
    public List<PetResponse> findByOwner(
            @RequestParam Long ownerId) {
        return petService.findByOwner(ownerId);
    }
}
