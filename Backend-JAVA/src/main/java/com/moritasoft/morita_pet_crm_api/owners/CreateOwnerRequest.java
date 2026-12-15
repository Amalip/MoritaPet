package com.moritasoft.morita_pet_crm_api.owners;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateOwnerRequest(
                @NotBlank(message = "El nombre completo es obligatorio") @Size(max = 150, message = "El nombre completo no puede tener más de 150 caracteres") String fullName,

                @NotBlank(message = "El teléfono es obligatorio") @Size(max = 30, message = "El teléfono no puede tener más de 30 caracteres") String phoneNumber,

                @Email(message = "El formato del correo no es válido") @Size(max = 150, message = "El correo no puede tener más de 150 caracteres") String email,

                @Size(max = 500, message = "Las notas no pueden tener más de 500 caracteres") String notes) {
}