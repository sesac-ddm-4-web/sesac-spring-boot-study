package com.kdongd.witudy.dto.request;

import jakarta.validation.constraints.Size;

// 자기소개는 비워둘 수 있으므로 @NotBlank를 붙이지 않는다. (null 또는 빈 문자열로 지우기 가능)
public record IntroductionUpdateRequest(
        @Size(max = 500, message = "자기소개는 500자 이하여야 합니다.")
        String introduction
) {
}
