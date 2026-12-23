package com.moritasoft.morita_pet_crm_api.utils;

import java.util.List;

public final class SecurityConstants {

    public static final String BEARER_PREFIX = "Bearer ";
    public static final String JWT_USER_ID_CLAIM = "userId";
    public static final String JWT_COMPANY_ID_CLAIM = "companyId";
    public static final String JWT_ROLE_CLAIM = "role";
    public static final String ROLE_AUTHORITY_PREFIX = "ROLE_";
    public static final String USER_LIST_PRE_AUTHORIZE =
        "hasAnyRole('ADMIN', 'SUPER_ADMIN')";
    public static final String JWT_SECRET_PROPERTY = "${app.jwt.secret}";
    public static final String JWT_EXPIRATION_MS_PROPERTY = "${app.jwt.expiration-ms}";

    public static final String ERROR_PATH = "/error";
    public static final String CORS_PATH = "/**";
    public static final List<String> CORS_ALLOWED_ORIGINS =
        List.of("http://localhost:5173");
    public static final List<String> CORS_ALLOWED_METHODS =
        List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS");
    public static final List<String> CORS_ALLOWED_HEADERS =
        List.of("Authorization", "Content-Type");

    public static final String UTF_8 = "UTF-8";
    public static final String PROBLEM_DETAIL_JSON = """
            {
              "title": "%s",
              "status": %d,
              "detail": "%s"
            }
            """;

    private SecurityConstants() {
    }
}
