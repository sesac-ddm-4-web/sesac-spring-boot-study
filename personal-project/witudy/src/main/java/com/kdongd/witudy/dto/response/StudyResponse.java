package com.kdongd.witudy.dto.response;

import com.kdongd.witudy.domain.Member;
import com.kdongd.witudy.domain.Study;

import java.time.LocalDateTime;

// 스터디 상세용: 스터디장 정보와 현재 인원 포함
public record StudyResponse(
        Long id,
        String title,
        String description,
        int maxMembers,
        int currentMembers,
        boolean recruiting,
        Long leaderId,
        String leaderNickname,
        LocalDateTime createdAt
) {

    public static StudyResponse of(Study study, int currentMembers, Member leader) {
        return new StudyResponse(
                study.getId(),
                study.getTitle(),
                study.getDescription(),
                study.getMaxMembers(),
                currentMembers,
                currentMembers < study.getMaxMembers(),
                leader != null ? leader.getId() : null,
                leader != null ? leader.getNickname() : null,
                study.getCreatedAt()
        );
    }
}
