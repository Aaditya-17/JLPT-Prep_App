package com.jlpt.backend.controller;

import com.jlpt.backend.dto.AnswerRequest;
import com.jlpt.backend.dto.AnswerResponse;
import com.jlpt.backend.dto.ProgressResponse;
import com.jlpt.backend.dto.QuestionResponse;
import com.jlpt.backend.entity.Question;
import com.jlpt.backend.service.QuestionsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@RestController
public class QuestionsController {

    private final QuestionsService questionsService;

    public QuestionsController(QuestionsService questionsService){
        this.questionsService=questionsService;
    }

    @GetMapping("/questions")
    public ResponseEntity<List<QuestionResponse>> getAll(){
        List<QuestionResponse> questions = questionsService.getAllQuestions();
        return ResponseEntity.ok(
                questions
        );
    }

    @PostMapping("/check")
    public ResponseEntity<AnswerResponse> checkAnswer(@RequestBody AnswerRequest answerRequest,@AuthenticationPrincipal Jwt jwt){
        Long userld = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(questionsService.checkAnswer(answerRequest,userld));
    }

    @GetMapping("reviews/due")
    public ResponseEntity<List<QuestionResponse>> getAllReviews(@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
        return ResponseEntity.ok(questionsService.getAllReviewsDue(userId,today));
    }

    @GetMapping("/progress")
    public ResponseEntity<ProgressResponse> getProgress(@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(questionsService.getProgress(userId));
    }
}
