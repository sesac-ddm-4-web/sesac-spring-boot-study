package com.kdongd.witudy.controller;

import com.kdongd.witudy.dto.response.StudyMemberResponse;
import com.kdongd.witudy.service.StudyMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/studies/{studyId}/members")
@RequiredArgsConstructor
public class StudyMemberController {

    private final StudyMemberService studyMemberService;

    // 토큰의 회원이 참여한다. (남을 대신 참여시킬 수 없음)
    @PostMapping
    public ResponseEntity<StudyMemberResponse> join(@PathVariable Long studyId,
                                                    @AuthenticationPrincipal Long memberId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studyMemberService.join(studyId, memberId));
    }

    // 토큰의 회원이 탈퇴한다. (남을 탈퇴시킬 수 없음)
    @DeleteMapping("/me")
    public ResponseEntity<Void> leave(@PathVariable Long studyId,
                                      @AuthenticationPrincipal Long memberId) {
        studyMemberService.leave(studyId, memberId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<StudyMemberResponse>> getMembers(@PathVariable Long studyId) {
        return ResponseEntity.ok(studyMemberService.getMembers(studyId));
    }
}
