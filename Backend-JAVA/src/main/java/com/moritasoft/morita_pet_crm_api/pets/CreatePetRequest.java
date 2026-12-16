package com.moritasoft.morita_pet_crm_api.pets;

import com.moritasoft.morita_pet_crm_api.utils.ApiMessages;
import com.moritasoft.morita_pet_crm_api.utils.RequestSanitizers;
import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreatePetRequest(

        @Positive(message = ApiMessages.OWNER_ID_POSITIVE)
        @NotNull(message = ApiMessages.OWNER_ID_REQUIRED)
        Long ownerId,

        @NotBlank(message = ApiMessages.PET_NAME_REQUIRED)
        @Size(max = 100, message = ApiMessages.PET_NAME_TOO_LONG)
        String name,

        @NotBlank(message = ApiMessages.SPECIES_REQUIRED)
        @Size(max = 50, message = ApiMessages.SPECIES_TOO_LONG)
        String species,

        @Size(max = 100, message = ApiMessages.BREED_TOO_LONG)
        String breed,

        @PastOrPresent(message = ApiMessages.BIRTH_DATE_IN_FUTURE)
        LocalDate birthDate
) {

    public CreatePetRequest {
        name = RequestSanitizers.strip(name);
        species = RequestSanitizers.strip(species);
        breed = RequestSanitizers.strip(breed);
    }
}
