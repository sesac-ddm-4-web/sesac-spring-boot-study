package com.kdongd.witudy.controller;

import com.kdongd.witudy.dto.request.StudyCreateRequest;
import com.kdongd.witudy.dto.response.StudyResponse;
import com.kdongd.witudy.dto.response.StudySummaryResponse;
import com.kdongd.witudy.service.StudyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/studies")
@RequiredArgsConstructor
public class StudyController {

    private final StudyService studyService;

    @PostMapping
    public ResponseEntity<StudyResponse> createStudy(@AuthenticationPrincipal Long memberId,
                                                     @Valid @RequestBody StudyCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studyService.createStudy(memberId, request));
    }

    @GetMapping
    public ResponseEntity<List<StudySummaryResponse>> getStudies() {
        return ResponseEntity.ok(studyService.getStudies());
    }

    @GetMapping("/{studyId}")
    public ResponseEntity<StudyResponse> getStudy(@PathVariable Long studyId) {
        return ResponseEntity.ok(studyService.getStudy(studyId));
    }
}
