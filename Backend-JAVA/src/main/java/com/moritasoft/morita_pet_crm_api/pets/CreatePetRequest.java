package com.moritasoft.morita_pet_crm_api.pets;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreatePetRequest(

                @Positive(message = "El ID del dueño debe ser un número positivo") @NotNull(message = "El ID del dueño es obligatorio") Long ownerId,

                @NotBlank(message = "El nombre de la mascota es obligatorio") @Size(max = 100, message = "El nombre de la mascota no puede tener más de 100 caracteres") String name,

                @NotBlank(message = "La especie de la mascota es obligatoria") @Size(max = 50, message = "La especie de la mascota no puede tener más de 50 caracteres") String species,

                @Size(max = 100, message = "La raza de la mascota no puede tener más de 100 caracteres") String breed,

                @PastOrPresent(message = "La fecha de nacimiento no puede ser futura") LocalDate birthDate) {
}
