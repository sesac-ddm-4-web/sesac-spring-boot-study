package com.kdongd.witudy.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record ScheduleCreateRequest(
        @NotBlank(message = "일정 제목은 필수입니다.")
        @Size(max = 50, message = "일정 제목은 50자 이하여야 합니다.")
        String title,

        // 예: "2026-12-05T19:00:00"
        @NotNull(message = "모임 시간은 필수입니다.")
        LocalDateTime startAt,

        @Size(max = 100, message = "장소는 100자 이하여야 합니다.")
        String location
) {
}
