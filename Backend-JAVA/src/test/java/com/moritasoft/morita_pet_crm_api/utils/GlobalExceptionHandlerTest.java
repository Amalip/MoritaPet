package com.moritasoft.morita_pet_crm_api.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handlePropertyReference_shouldReturnBadRequest() {
        // GIVEN
        PropertyReferenceException exception = mock(PropertyReferenceException.class);

        // WHEN
        ProblemDetail detail = handler.handlePropertyReference(exception);

        // THEN
        assertThat(detail.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(detail.getDetail()).isEqualTo(ApiMessages.INVALID_SORT_PARAMETER);
    }
}
