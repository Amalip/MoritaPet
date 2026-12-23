package com.moritasoft.morita_pet_crm_api.utils;

public final class ApiEndpoints {

    public static final String API_V1 = "/api/v1";

    public static final String AUTH_LOGIN = API_V1 + "/auth/login";

    public static final String OWNERS = API_V1 + "/owners";
    public static final String OWNER_BY_ID = "/{id}";
    public static final String OWNER_VISIT = "/{id}/visit";

    public static final String PETS = API_V1 + "/pets";
    public static final String PET_BY_ID = "/{id}";

    private ApiEndpoints() {
    }
}
