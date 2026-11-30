package com.kdongd.witudy.service;

import com.kdongd.witudy.domain.Member;
import com.kdongd.witudy.dto.request.IntroductionUpdateRequest;
import com.kdongd.witudy.dto.request.NicknameUpdateRequest;
import com.kdongd.witudy.dto.response.MemberProfileResponse;
import com.kdongd.witudy.dto.response.MemberResponse;
import com.kdongd.witudy.exception.BusinessException;
import com.kdongd.witudy.exception.ErrorCode;
import com.kdongd.witudy.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberResponse getMyInfo(Long memberId) {
        return MemberResponse.from(findMember(memberId));
    }

    public MemberProfileResponse getMemberProfile(Long memberId) {
        return MemberProfileResponse.from(findMember(memberId));
    }

    @Transactional
    public MemberResponse updateNickname(Long memberId, NicknameUpdateRequest request) {
        Member member = findMember(memberId);

        // 현재 닉네임과 같으면 중복 검사 없이 통과, 다르면 다른 회원이 쓰고 있는지 확인
        if (!member.getNickname().equals(request.nickname())
                && memberRepository.existsByNickname(request.nickname())) {
            throw new BusinessException(ErrorCode.DUPLICATE_NICKNAME);
        }

        // 변경 감지(Dirty Checking): 엔티티 값만 바꾸면 트랜잭션이 끝날 때 UPDATE 쿼리가 나간다.
        member.updateNickname(request.nickname());
        return MemberResponse.from(member);
    }

    @Transactional
    public MemberResponse updateIntroduction(Long memberId, IntroductionUpdateRequest request) {
        Member member = findMember(memberId);
        member.getProfile().updateIntroduction(request.introduction());
        return MemberResponse.from(member);
    }

    private Member findMember(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
    }
}
