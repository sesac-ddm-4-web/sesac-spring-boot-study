package com.kdongd.witudy.controller;

import com.kdongd.witudy.dto.request.ScheduleCreateRequest;
import com.kdongd.witudy.dto.response.ScheduleResponse;
import com.kdongd.witudy.service.ScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/studies/{studyId}/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    @PostMapping
    public ResponseEntity<ScheduleResponse> createSchedule(@PathVariable Long studyId,
                                                           @AuthenticationPrincipal Long memberId,
                                                           @Valid @RequestBody ScheduleCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(scheduleService.createSchedule(studyId, memberId, request));
    }

    @GetMapping
    public ResponseEntity<List<ScheduleResponse>> getSchedules(@PathVariable Long studyId) {
        return ResponseEntity.ok(scheduleService.getSchedules(studyId));
    }
}
