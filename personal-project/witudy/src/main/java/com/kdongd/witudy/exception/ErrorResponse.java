package com.kdongd.witudy.exception;

public record ErrorResponse(
        int status,
        String code,
        String message
) {

    public static ErrorResponse of(ErrorCode errorCode) {
        return new ErrorResponse(errorCode.getStatus().value(), errorCode.name(), errorCode.getMessage());
    }

    public static ErrorResponse of(ErrorCode errorCode, String message) {
        return new ErrorResponse(errorCode.getStatus().value(), errorCode.name(), message);
    }

    // Security 필터 단계(컨트롤러 밖)에서는 Jackson 변환을 거치지 않으므로 JSON 문자열을 직접 만든다.
    public String toJson() {
        return "{\"status\":" + status
                + ",\"code\":\"" + escape(code)
                + "\",\"message\":\"" + escape(message) + "\"}";
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
