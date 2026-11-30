package com.kdongd.witudy.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StudyCreateRequest(
        @NotBlank(message = "스터디 제목은 필수입니다.")
        @Size(max = 50, message = "스터디 제목은 50자 이하여야 합니다.")
        String title,

        @NotBlank(message = "스터디 설명은 필수입니다.")
        @Size(max = 1000, message = "스터디 설명은 1000자 이하여야 합니다.")
        String description,

        // 정원에는 스터디장도 포함되므로 최소 2명이다.
        @NotNull(message = "정원은 필수입니다.")
        @Min(value = 2, message = "정원은 스터디장을 포함해 2명 이상이어야 합니다.")
        Integer maxMembers
) {
}
