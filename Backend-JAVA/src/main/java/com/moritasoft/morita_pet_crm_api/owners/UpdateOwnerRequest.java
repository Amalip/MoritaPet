package com.moritasoft.morita_pet_crm_api.owners;

import com.moritasoft.morita_pet_crm_api.utils.ApiMessages;
import com.moritasoft.morita_pet_crm_api.utils.RequestSanitizers;
import com.moritasoft.morita_pet_crm_api.utils.validation.PhoneNumber;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateOwnerRequest(
        @NotBlank(message = ApiMessages.OWNER_FULL_NAME_REQUIRED)
        @Size(max = 150, message = ApiMessages.OWNER_FULL_NAME_TOO_LONG)
        String fullName,

        @PhoneNumber
        String phoneNumber,

        @Email(message = ApiMessages.EMAIL_INVALID)
        @Size(max = 150, message = ApiMessages.EMAIL_TOO_LONG)
        String email,

        @Size(max = 500, message = ApiMessages.NOTES_TOO_LONG)
        String notes
) {

    public UpdateOwnerRequest {
        fullName = RequestSanitizers.strip(fullName);
        email = RequestSanitizers.strip(email);
        notes = RequestSanitizers.strip(notes);
        phoneNumber = RequestSanitizers.sanitizePhoneNumber(phoneNumber);
    }
}