package com.moritasoft.morita_pet_crm_api.utils;

public final class ApiMessages {

    public static final String OWNER_FULL_NAME_REQUIRED =
        "El nombre completo es obligatorio";
    public static final String OWNER_FULL_NAME_TOO_LONG =
        "El nombre completo no puede tener más de 150 caracteres";
    public static final String PHONE_REQUIRED =
        "El teléfono es obligatorio";
    public static final String PHONE_INVALID =
        "El teléfono no tiene un formato válido";
    public static final String PHONE_TOO_LONG =
        "El teléfono no puede tener más de 30 caracteres";
    public static final String PHONE_GENERIC =
        "El teléfono no es válido";
    public static final String EMAIL_INVALID =
        "El formato del correo no es válido";
    public static final String EMAIL_TOO_LONG =
        "El correo no puede tener más de 150 caracteres";
    public static final String NOTES_TOO_LONG =
        "Las notas no pueden tener más de 500 caracteres";

    public static final String OWNER_ID_POSITIVE =
        "El ID del dueño debe ser un número positivo";
    public static final String OWNER_ID_REQUIRED =
        "El ID del dueño es obligatorio";
    public static final String PET_NAME_REQUIRED =
        "El nombre de la mascota es obligatorio";
    public static final String PET_NAME_TOO_LONG =
        "El nombre de la mascota no puede tener más de 100 caracteres";
    public static final String SPECIES_REQUIRED =
        "La especie de la mascota es obligatoria";
    public static final String SPECIES_TOO_LONG =
        "La especie de la mascota no puede tener más de 50 caracteres";
    public static final String BREED_TOO_LONG =
        "La raza de la mascota no puede tener más de 100 caracteres";
    public static final String BIRTH_DATE_IN_FUTURE =
        "La fecha de nacimiento no puede ser futura";

    public static final String OWNER_NOT_FOUND =
        "No se encontró el dueño con el ID proporcionado";
    public static final String OWNER_NOT_FOUND_BY_PHONE =
        "No se encontró el dueño con el número de teléfono proporcionado";
    public static final String OWNER_PHONE_CONFLICT =
        "Ya existe un cliente registrado con ese número de teléfono";
    public static final String OWNER_PHONE_CONFLICT_ON_UPDATE =
        "Ya existe otro cliente registrado con ese número de teléfono";
    public static final String PET_NOT_FOUND =
        "No se encontró la mascota con el ID proporcionado";
    public static final String PET_NAME_CONFLICT =
        "Ya existe una mascota registrada con ese nombre para este dueño";
    public static final String COMPANY_NOT_FOUND =
        "No se encontró la compañía autenticada";

    public static final String INTERNAL_ERROR =
        "Ocurrió un error interno inesperado";
    public static final String DATA_INTEGRITY_ERROR =
        "Violación de integridad de datos";
    public static final String LOG_UNEXPECTED_ERROR =
        "Error inesperado en la API";
    public static final String VALIDATION_ERROR = "Error de validación en los datos enviados";
    public static final String BAD_REQUEST_ERROR = "Solicitud incorrecta";
    public static final String INVALID_SORT_PARAMETER =
        "El campo de ordenamiento solicitado no está permitido";
    
    public static final String AUTHENTICATION_REQUIRED =
        "Se requiere autenticación o el token no es válido";
    public static final String ACCESS_DENIED =
        "No tienes permiso para acceder a este recurso";
    public static final String INVALID_CREDENTIALS =
        "Nombre de usuario o contraseña inválidos";
    public static final String USERNAME_REQUIRED =
        "El nombre de usuario es obligatorio";
    public static final String USERNAME_TOO_LONG =
        "El nombre de usuario no puede tener más de 60 caracteres";
    public static final String PASSWORD_REQUIRED =
        "La contraseña es obligatoria";
    public static final String PASSWORD_TOO_LONG =
        "La contraseña no puede tener más de 72 caracteres";
    public static final String ACCOUNT_OR_COMPANY_INACTIVE =
        "La cuenta de usuario o la suscripción de la compañía está inactiva";

    private ApiMessages() {
    }
}