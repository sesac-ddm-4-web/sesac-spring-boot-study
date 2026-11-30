package com.kdongd.witudy.dto.response;

import com.kdongd.witudy.domain.Member;

// 다른 회원 조회용: 이메일은 노출하지 않는다.
public record MemberProfileResponse(
        Long id,
        String nickname,
        String introduction
) {

    public static MemberProfileResponse from(Member member) {
        return new MemberProfileResponse(
                member.getId(),
                member.getNickname(),
                member.getProfile().getIntroduction()
        );
    }
}
