package com.kdongd.witudy.service;

import com.kdongd.witudy.domain.Member;
import com.kdongd.witudy.dto.request.ScheduleCreateRequest;
import com.kdongd.witudy.dto.request.StudyCreateRequest;
import com.kdongd.witudy.dto.response.ScheduleResponse;
import com.kdongd.witudy.dto.response.StudyResponse;
import com.kdongd.witudy.exception.BusinessException;
import com.kdongd.witudy.exception.ErrorCode;
import com.kdongd.witudy.repository.MemberRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class ScheduleServiceTest {

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private StudyService studyService;

    @Autowired
    private StudyMemberService studyMemberService;

    @Autowired
    private MemberRepository memberRepository;

    @Test
    @DisplayName("일반 멤버가 일정을 등록하면 NOT_STUDY_LEADER 예외가 발생한다")
    void memberCannotCreateSchedule() {
        StudyResponse study = createStudy(saveMember());
        Member member = saveMember();
        studyMemberService.join(study.id(), member.getId());

        assertThatThrownBy(() -> scheduleService.createSchedule(study.id(), member.getId(), scheduleRequest("1주차", 5)))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.NOT_STUDY_LEADER));
    }

    @Test
    @DisplayName("참여하지 않은 회원이 일정을 등록해도 NOT_STUDY_LEADER 예외가 발생한다")
    void outsiderCannotCreateSchedule() {
        StudyResponse study = createStudy(saveMember());
        Long outsiderId = saveMember().getId();

        assertThatThrownBy(() -> scheduleService.createSchedule(study.id(), outsiderId, scheduleRequest("1주차", 5)))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.NOT_STUDY_LEADER));
    }

    @Test
    @DisplayName("스터디장은 일정을 등록할 수 있고, 일정 목록은 모임 시간순으로 조회된다")
    void leaderCreatesSchedulesSortedByStartAt() {
        Member leader = saveMember();
        StudyResponse study = createStudy(leader);

        scheduleService.createSchedule(study.id(), leader.getId(), scheduleRequest("2주차", 12));
        scheduleService.createSchedule(study.id(), leader.getId(), scheduleRequest("OT", 1));

        List<ScheduleResponse> schedules = scheduleService.getSchedules(study.id());
        assertThat(schedules).extracting(ScheduleResponse::title).containsExactly("OT", "2주차");
    }

    private ScheduleCreateRequest scheduleRequest(String title, int dayOfMonth) {
        return new ScheduleCreateRequest(title, LocalDateTime.of(2026, 12, dayOfMonth, 19, 0), "온라인");
    }

    private StudyResponse createStudy(Member leader) {
        return studyService.createStudy(leader.getId(),
                new StudyCreateRequest("테스트 스터디", "테스트 설명", 4));
    }

    private Member saveMember() {
        String unique = UUID.randomUUID().toString().substring(0, 8);
        return memberRepository.save(new Member(unique + "@witudy.com", "encoded-password", "m" + unique));
    }
}
