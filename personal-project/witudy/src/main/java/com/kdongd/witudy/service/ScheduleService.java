package com.kdongd.witudy.service;

import com.kdongd.witudy.domain.Schedule;
import com.kdongd.witudy.domain.Study;
import com.kdongd.witudy.domain.StudyMember;
import com.kdongd.witudy.dto.request.ScheduleCreateRequest;
import com.kdongd.witudy.dto.response.ScheduleResponse;
import com.kdongd.witudy.exception.BusinessException;
import com.kdongd.witudy.exception.ErrorCode;
import com.kdongd.witudy.repository.ScheduleRepository;
import com.kdongd.witudy.repository.StudyMemberRepository;
import com.kdongd.witudy.repository.StudyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final StudyRepository studyRepository;
    private final StudyMemberRepository studyMemberRepository;

    @Transactional
    public ScheduleResponse createSchedule(Long studyId, Long memberId, ScheduleCreateRequest request) {
        Study study = studyRepository.findById(studyId)
                .orElseThrow(() -> new BusinessException(ErrorCode.STUDY_NOT_FOUND));

        // 일정 등록은 해당 스터디의 스터디장만 가능하다.
        // 참여하지 않은 회원이거나 일반 멤버라면 403
        boolean isLeader = studyMemberRepository.findByStudyIdAndMemberId(studyId, memberId)
                .map(StudyMember::isLeader)
                .orElse(false);
        if (!isLeader) {
            throw new BusinessException(ErrorCode.NOT_STUDY_LEADER);
        }

        Schedule schedule = scheduleRepository.save(
                new Schedule(study, request.title(), request.startAt(), request.location())
        );
        return ScheduleResponse.from(schedule);
    }

    public List<ScheduleResponse> getSchedules(Long studyId) {
        if (!studyRepository.existsById(studyId)) {
            throw new BusinessException(ErrorCode.STUDY_NOT_FOUND);
        }

        return scheduleRepository.findAllByStudyIdOrderByStartAtAsc(studyId).stream()
                .map(ScheduleResponse::from)
                .toList();
    }
}
