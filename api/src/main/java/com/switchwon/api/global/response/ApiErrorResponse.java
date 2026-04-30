package com.switchwon.api.global.response;

public record ApiErrorResponse(
        String code,
        String message
) {
}
