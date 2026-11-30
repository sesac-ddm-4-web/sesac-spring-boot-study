package com.kdongd.witudy.controller;

import com.kdongd.witudy.dto.request.IntroductionUpdateRequest;
import com.kdongd.witudy.dto.request.NicknameUpdateRequest;
import com.kdongd.witudy.dto.response.MemberProfileResponse;
import com.kdongd.witudy.dto.response.MemberResponse;
import com.kdongd.witudy.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @GetMapping("/me")
    public ResponseEntity<MemberResponse> getMyInfo(@AuthenticationPrincipal Long memberId) {
        return ResponseEntity.ok(memberService.getMyInfo(memberId));
    }

    @GetMapping("/{memberId}")
    public ResponseEntity<MemberProfileResponse> getMemberProfile(@PathVariable Long memberId) {
        return ResponseEntity.ok(memberService.getMemberProfile(memberId));
    }

    @PatchMapping("/me/nickname")
    public ResponseEntity<MemberResponse> updateNickname(@AuthenticationPrincipal Long memberId,
                                                         @Valid @RequestBody NicknameUpdateRequest request) {
        return ResponseEntity.ok(memberService.updateNickname(memberId, request));
    }

    @PatchMapping("/me/profile")
    public ResponseEntity<MemberResponse> updateIntroduction(@AuthenticationPrincipal Long memberId,
                                                             @Valid @RequestBody IntroductionUpdateRequest request) {
        return ResponseEntity.ok(memberService.updateIntroduction(memberId, request));
    }
}
