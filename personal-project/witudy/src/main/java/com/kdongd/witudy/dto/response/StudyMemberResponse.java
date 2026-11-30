package com.kdongd.witudy.dto.response;

import com.kdongd.witudy.domain.StudyMember;
import com.kdongd.witudy.domain.StudyRole;

import java.time.LocalDateTime;

// 참여자 목록용
public record StudyMemberResponse(
        Long memberId,
        String nickname,
        StudyRole role,
        LocalDateTime joinedAt
) {

    public static StudyMemberResponse from(StudyMember studyMember) {
        return new StudyMemberResponse(
                studyMember.getMember().getId(),
                studyMember.getMember().getNickname(),
                studyMember.getRole(),
                studyMember.getJoinedAt()
        );
    }
}
