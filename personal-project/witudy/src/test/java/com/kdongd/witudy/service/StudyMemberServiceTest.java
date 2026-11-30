package com.kdongd.witudy.service;

import com.kdongd.witudy.domain.Member;
import com.kdongd.witudy.domain.StudyRole;
import com.kdongd.witudy.dto.request.StudyCreateRequest;
import com.kdongd.witudy.dto.response.StudyMemberResponse;
import com.kdongd.witudy.dto.response.StudyResponse;
import com.kdongd.witudy.exception.BusinessException;
import com.kdongd.witudy.exception.ErrorCode;
import com.kdongd.witudy.repository.MemberRepository;
import com.kdongd.witudy.repository.StudyMemberRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class StudyMemberServiceTest {

    @Autowired
    private StudyService studyService;

    @Autowired
    private StudyMemberService studyMemberService;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private StudyMemberRepository studyMemberRepository;

    @Test
    @DisplayName("스터디를 개설하면 개설자가 스터디장(LEADER)으로 자동 등록된다")
    void createStudyRegistersLeader() {
        Member leader = saveMember();

        StudyResponse study = createStudy(leader, 4);

        List<StudyMemberResponse> members = studyMemberService.getMembers(study.id());
        assertThat(members).hasSize(1);
        assertThat(members.get(0).memberId()).isEqualTo(leader.getId());
        assertThat(members.get(0).role()).isEqualTo(StudyRole.LEADER);
        assertThat(study.currentMembers()).isEqualTo(1);
    }

    @Test
    @DisplayName("이미 참여 중인 스터디에 다시 참여하면 ALREADY_JOINED 예외가 발생한다")
    void joinTwice() {
        StudyResponse study = createStudy(saveMember(), 4);
        Member member = saveMember();
        studyMemberService.join(study.id(), member.getId());

        assertThatThrownBy(() -> studyMemberService.join(study.id(), member.getId()))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.ALREADY_JOINED));
    }

    @Test
    @DisplayName("정원이 가득 찬 스터디에 참여하면 STUDY_FULL 예외가 발생한다 (정원에 스터디장 포함)")
    void joinFullStudy() {
        StudyResponse study = createStudy(saveMember(), 2);
        studyMemberService.join(study.id(), saveMember().getId());

        Long thirdMemberId = saveMember().getId();
        assertThatThrownBy(() -> studyMemberService.join(study.id(), thirdMemberId))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.STUDY_FULL));
    }

    @Test
    @DisplayName("스터디장은 탈퇴할 수 없다")
    void leaderCannotLeave() {
        Member leader = saveMember();
        StudyResponse study = createStudy(leader, 4);

        assertThatThrownBy(() -> studyMemberService.leave(study.id(), leader.getId()))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.LEADER_CANNOT_LEAVE));
    }

    @Test
    @DisplayName("멤버가 탈퇴하면 가입 기록이 삭제되고, 다시 탈퇴하면 STUDY_MEMBER_NOT_FOUND 예외가 발생한다")
    void leave() {
        StudyResponse study = createStudy(saveMember(), 4);
        Member member = saveMember();
        studyMemberService.join(study.id(), member.getId());

        studyMemberService.leave(study.id(), member.getId());

        assertThat(studyMemberRepository.existsByStudyIdAndMemberId(study.id(), member.getId())).isFalse();
        assertThatThrownBy(() -> studyMemberService.leave(study.id(), member.getId()))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.STUDY_MEMBER_NOT_FOUND));
    }

    @Test
    @DisplayName("동시에 10명이 참여 신청해도 정원(5명)을 넘지 않는다 - 비관적 락 검증")
    void concurrentJoinDoesNotExceedCapacity() throws InterruptedException {
        int maxMembers = 5;
        int applicants = 10;
        StudyResponse study = createStudy(saveMember(), maxMembers);

        List<Long> memberIds = new ArrayList<>();
        for (int i = 0; i < applicants; i++) {
            memberIds.add(saveMember().getId());
        }

        ExecutorService executor = Executors.newFixedThreadPool(applicants);
        CountDownLatch ready = new CountDownLatch(applicants);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(applicants);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger full = new AtomicInteger();

        for (Long memberId : memberIds) {
            executor.submit(() -> {
                ready.countDown();
                try {
                    start.await();  // 모든 스레드가 준비되면 동시에 출발
                    studyMemberService.join(study.id(), memberId);
                    success.incrementAndGet();
                } catch (BusinessException e) {
                    if (e.getErrorCode() == ErrorCode.STUDY_FULL) {
                        full.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }

        ready.await();
        start.countDown();
        done.await(30, TimeUnit.SECONDS);
        executor.shutdown();

        // 스터디장 1명 + 성공 4명 = 정원 5명, 나머지 6명은 STUDY_FULL
        assertThat(success.get()).isEqualTo(maxMembers - 1);
        assertThat(full.get()).isEqualTo(applicants - (maxMembers - 1));
        assertThat(studyMemberRepository.countByStudyId(study.id())).isEqualTo(maxMembers);
    }

    private StudyResponse createStudy(Member leader, int maxMembers) {
        return studyService.createStudy(leader.getId(),
                new StudyCreateRequest("테스트 스터디", "테스트 설명", maxMembers));
    }

    private Member saveMember() {
        String unique = UUID.randomUUID().toString().substring(0, 8);
        return memberRepository.save(new Member(unique + "@witudy.com", "encoded-password", "m" + unique));
    }
}
