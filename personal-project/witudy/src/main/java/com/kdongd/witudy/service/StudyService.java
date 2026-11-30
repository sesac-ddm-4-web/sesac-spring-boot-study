package com.kdongd.witudy.service;

import com.kdongd.witudy.domain.Member;
import com.kdongd.witudy.domain.Study;
import com.kdongd.witudy.domain.StudyMember;
import com.kdongd.witudy.domain.StudyRole;
import com.kdongd.witudy.dto.request.StudyCreateRequest;
import com.kdongd.witudy.dto.response.StudyResponse;
import com.kdongd.witudy.dto.response.StudySummaryResponse;
import com.kdongd.witudy.exception.BusinessException;
import com.kdongd.witudy.exception.ErrorCode;
import com.kdongd.witudy.repository.MemberRepository;
import com.kdongd.witudy.repository.StudyMemberCount;
import com.kdongd.witudy.repository.StudyMemberRepository;
import com.kdongd.witudy.repository.StudyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudyService {

    private final StudyRepository studyRepository;
    private final StudyMemberRepository studyMemberRepository;
    private final MemberRepository memberRepository;

    // 스터디 저장과 개설자의 LEADER 등록을 한 트랜잭션으로 묶는다.
    // 둘 중 하나라도 실패하면 둘 다 취소되어 "스터디장 없는 스터디"가 생기지 않는다.
    @Transactional
    public StudyResponse createStudy(Long memberId, StudyCreateRequest request) {
        Member leader = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

        Study study = studyRepository.save(
                new Study(request.title(), request.description(), request.maxMembers())
        );
        studyMemberRepository.save(new StudyMember(leader, study, StudyRole.LEADER));

        return StudyResponse.of(study, 1, leader);
    }

    public List<StudySummaryResponse> getStudies() {
        List<Study> studies = studyRepository.findAllByOrderByCreatedAtDesc();

        // 스터디별 인원수를 쿼리 한 번으로 가져와 Map으로 만든다. (스터디마다 count 쿼리를 날리지 않음)
        Map<Long, Long> memberCounts = studyMemberRepository.countGroupByStudy().stream()
                .collect(Collectors.toMap(StudyMemberCount::getStudyId, StudyMemberCount::getMemberCount));

        return studies.stream()
                .map(study -> StudySummaryResponse.of(
                        study,
                        memberCounts.getOrDefault(study.getId(), 0L).intValue()
                ))
                .toList();
    }

    public StudyResponse getStudy(Long studyId) {
        Study study = studyRepository.findById(studyId)
                .orElseThrow(() -> new BusinessException(ErrorCode.STUDY_NOT_FOUND));

        int currentMembers = (int) studyMemberRepository.countByStudyId(studyId);
        Member leader = studyMemberRepository.findWithMemberByStudyIdAndRole(studyId, StudyRole.LEADER)
                .map(StudyMember::getMember)
                .orElse(null);

        return StudyResponse.of(study, currentMembers, leader);
    }
}
