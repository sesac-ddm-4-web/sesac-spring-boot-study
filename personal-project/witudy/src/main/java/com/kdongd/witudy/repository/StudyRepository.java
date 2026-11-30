package com.kdongd.witudy.repository;

import com.kdongd.witudy.domain.Study;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudyRepository extends JpaRepository<Study, Long> {

    List<Study> findAllByOrderByCreatedAtDesc();

    // 참여 신청 시 스터디 행에 비관적 락(SELECT ... FOR UPDATE)을 건다.
    // 같은 스터디에 동시에 참여 신청이 들어와도 한 트랜잭션씩 순서대로 인원수를 검사하게 되어 정원을 넘지 않는다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Study s where s.id = :studyId")
    Optional<Study> findByIdForUpdate(@Param("studyId") Long studyId);
}
