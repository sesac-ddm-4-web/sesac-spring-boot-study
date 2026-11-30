package com.kdongd.witudy.service;

import com.kdongd.witudy.domain.Member;
import com.kdongd.witudy.domain.Study;
import com.kdongd.witudy.domain.StudyMember;
import com.kdongd.witudy.domain.StudyRole;
import com.kdongd.witudy.dto.response.StudyMemberResponse;
import com.kdongd.witudy.exception.BusinessException;
import com.kdongd.witudy.exception.ErrorCode;
import com.kdongd.witudy.repository.MemberRepository;
import com.kdongd.witudy.repository.StudyMemberRepository;
import com.kdongd.witudy.repository.StudyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// 스터디 참여·탈퇴·참여자 목록
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudyMemberService {

    private final StudyRepository studyRepository;
    private final StudyMemberRepository studyMemberRepository;
    private final MemberRepository memberRepository;

    @Transactional
    public StudyMemberResponse join(Long studyId, Long memberId) {
        // 1) 스터디 행에 비관적 락을 건다.
        //    같은 스터디에 대한 다른 참여 요청은 이 트랜잭션이 끝날 때까지 여기서 기다린다.
        Study study = studyRepository.findByIdForUpdate(studyId)
                .orElseThrow(() -> new BusinessException(ErrorCode.STUDY_NOT_FOUND));

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

        // 2) 중복 참여 검사 (DB 유니크 제약은 최후 방어선)
        if (studyMemberRepository.existsByStudyIdAndMemberId(studyId, memberId)) {
            throw new BusinessException(ErrorCode.ALREADY_JOINED);
        }

        // 3) 정원 검사: 정원에는 스터디장도 포함된다.
        //    락을 잡은 상태에서 세기 때문에, 동시에 신청해도 두 요청이 같은 인원수를 보고 둘 다 통과하는 일이 없다.
        long currentMembers = studyMemberRepository.countByStudyId(studyId);
        if (currentMembers >= study.getMaxMembers()) {
            throw new BusinessException(ErrorCode.STUDY_FULL);
        }

        StudyMember studyMember = studyMemberRepository.save(new StudyMember(member, study, StudyRole.MEMBER));
        return StudyMemberResponse.from(studyMember);
    }

    @Transactional
    public void leave(Long studyId, Long memberId) {
        if (!studyRepository.existsById(studyId)) {
            throw new BusinessException(ErrorCode.STUDY_NOT_FOUND);
        }

        StudyMember studyMember = studyMemberRepository.findByStudyIdAndMemberId(studyId, memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.STUDY_MEMBER_NOT_FOUND));

        // 스터디장은 탈퇴할 수 없다. (스터디장 없는 스터디가 생기는 것을 막음)
        if (studyMember.isLeader()) {
            throw new BusinessException(ErrorCode.LEADER_CANNOT_LEAVE);
        }

        // 탈퇴 = 가입 기록 행 삭제
        studyMemberRepository.delete(studyMember);
    }

    public List<StudyMemberResponse> getMembers(Long studyId) {
        if (!studyRepository.existsById(studyId)) {
            throw new BusinessException(ErrorCode.STUDY_NOT_FOUND);
        }

        return studyMemberRepository.findAllWithMemberByStudyId(studyId).stream()
                .map(StudyMemberResponse::from)
                .toList();
    }
}
