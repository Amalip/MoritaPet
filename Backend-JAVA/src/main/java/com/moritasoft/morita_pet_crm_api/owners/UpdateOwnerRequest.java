package com.moritasoft.morita_pet_crm_api.owners;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateOwnerRequest(
    @NotBlank(message = "El nombre completo es obligatorio")
    @Size(max = 150)
    String fullName,

    @NotBlank(message = "El teléfono es obligatorio")
    @Size(max = 30)
    String phoneNumber,

    @Email(message = "El formato del correo no es válido")
    @Size(max = 150)
    String email,

    @Size(max = 500)
    String notes
) {}