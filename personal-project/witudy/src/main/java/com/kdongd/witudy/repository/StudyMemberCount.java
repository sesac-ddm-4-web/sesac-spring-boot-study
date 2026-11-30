package com.kdongd.witudy.repository;

// 스터디별 참여 인원 집계 결과를 받는 인터페이스 프로젝션
public interface StudyMemberCount {

    Long getStudyId();

    Long getMemberCount();
}
