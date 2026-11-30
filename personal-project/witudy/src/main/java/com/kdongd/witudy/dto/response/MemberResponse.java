package com.kdongd.witudy.dto.response;

import com.kdongd.witudy.domain.Member;

import java.time.LocalDateTime;

// 내 정보 조회용: 이메일까지 포함한다.
public record MemberResponse(
        Long id,
        String email,
        String nickname,
        String introduction,
        LocalDateTime createdAt
) {

    public static MemberResponse from(Member member) {
        return new MemberResponse(
                member.getId(),
                member.getEmail(),
                member.getNickname(),
                member.getProfile().getIntroduction(),
                member.getCreatedAt()
        );
    }
}
