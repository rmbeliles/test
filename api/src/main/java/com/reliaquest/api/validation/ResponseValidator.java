package com.reliaquest.api.validation;

import com.reliaquest.api.model.ApiResponse;
import org.springframework.http.ResponseEntity;

/**
 * Utility class for validating API responses that checks if a response is successful and contains valid data.
 */
public final class ResponseValidator {

    private ResponseValidator() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Checks if a response is successful and contains valid data.
     *
     * @param response the ResponseEntity to check
     * @return true if response is 2xx, body is not null, and data is not null
     */
    public static <T> boolean isValid(ResponseEntity<ApiResponse<T>> response) {
        return response.getStatusCode().is2xxSuccessful()
                && response.getBody() != null
                && response.getBody().getData() != null;
    }
}
