package com.kdongd.witudy.repository;

import com.kdongd.witudy.domain.StudyMember;
import com.kdongd.witudy.domain.StudyRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudyMemberRepository extends JpaRepository<StudyMember, Long> {

    boolean existsByStudyIdAndMemberId(Long studyId, Long memberId);

    Optional<StudyMember> findByStudyIdAndMemberId(Long studyId, Long memberId);

    long countByStudyId(Long studyId);

    // 참여자 목록: 회원 닉네임까지 한 번에 가져와 N+1 문제를 막는다.
    @Query("""
            select sm from StudyMember sm
            join fetch sm.member
            where sm.study.id = :studyId
            order by sm.joinedAt asc, sm.id asc
            """)
    List<StudyMember> findAllWithMemberByStudyId(@Param("studyId") Long studyId);

    @Query("""
            select sm from StudyMember sm
            join fetch sm.member
            where sm.study.id = :studyId and sm.role = :role
            """)
    Optional<StudyMember> findWithMemberByStudyIdAndRole(@Param("studyId") Long studyId,
                                                          @Param("role") StudyRole role);

    // 스터디 목록 조회 시 스터디마다 count 쿼리를 날리지 않도록 한 번에 집계한다.
    @Query("""
            select sm.study.id as studyId, count(sm) as memberCount
            from StudyMember sm
            group by sm.study.id
            """)
    List<StudyMemberCount> countGroupByStudy();
}
