package com.kdongd.witudy.dto.response;

public record TokenResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long accessTokenExpiresIn
) {

    public static TokenResponse of(String accessToken, String refreshToken, long accessTokenExpiresIn) {
        return new TokenResponse(accessToken, refreshToken, "Bearer", accessTokenExpiresIn);
    }
}
