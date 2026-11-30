package com.kdongd.witudy.dto.response;

import com.kdongd.witudy.domain.Schedule;

import java.time.LocalDateTime;

public record ScheduleResponse(
        Long id,
        Long studyId,
        String title,
        LocalDateTime startAt,
        String location
) {

    public static ScheduleResponse from(Schedule schedule) {
        return new ScheduleResponse(
                schedule.getId(),
                schedule.getStudy().getId(),
                schedule.getTitle(),
                schedule.getStartAt(),
                schedule.getLocation()
        );
    }
}
