package com.zhimian.interview.controller;

import com.zhimian.interview.service.InterviewStreamService;
import com.zhimian.user.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/interviews")
public class InterviewStreamController {

    private final InterviewStreamService streamService;
    private final AuthService authService;

    public InterviewStreamController(InterviewStreamService streamService, AuthService authService) {
        this.streamService = streamService;
        this.authService = authService;
    }

    @GetMapping(value = "/{id}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@PathVariable Long id,
                             @RequestParam("token") String token,
                             @RequestParam(value = "afterSeq", defaultValue = "0") int afterSeq,
                             HttpServletResponse response) {
        Long userId = authService.authenticate(token);
        response.setHeader("Cache-Control", "no-cache");
        response.setHeader("X-Accel-Buffering", "no");
        return streamService.stream(userId, id, afterSeq);
    }
}