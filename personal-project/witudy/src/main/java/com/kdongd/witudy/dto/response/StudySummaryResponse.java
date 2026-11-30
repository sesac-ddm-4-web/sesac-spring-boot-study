package com.kdongd.witudy.dto.response;

import com.kdongd.witudy.domain.Study;

import java.time.LocalDateTime;

// 스터디 목록용
public record StudySummaryResponse(
        Long id,
        String title,
        int maxMembers,
        int currentMembers,
        boolean recruiting,
        LocalDateTime createdAt
) {

    public static StudySummaryResponse of(Study study, int currentMembers) {
        return new StudySummaryResponse(
                study.getId(),
                study.getTitle(),
                study.getMaxMembers(),
                currentMembers,
                currentMembers < study.getMaxMembers(),
                study.getCreatedAt()
        );
    }
}
