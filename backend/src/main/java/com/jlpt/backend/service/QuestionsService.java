package com.jlpt.backend.service;

import com.jlpt.backend.dto.AnswerRequest;
import com.jlpt.backend.dto.AnswerResponse;
import com.jlpt.backend.dto.QuestionResponse;
import com.jlpt.backend.entity.Question;
import com.jlpt.backend.exception.QuestionNotFoundException;
import com.jlpt.backend.repository.QuestionsRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class QuestionsService {

    private final QuestionsRepository questionsRepository;

    public QuestionsService(QuestionsRepository questionsRepository){
        this.questionsRepository=questionsRepository;
    }

    public List<QuestionResponse> getAllQuestions(){
        return questionsRepository.findAll().stream().map(this::toResponse).toList();
    }

    public AnswerResponse checkAnswer(AnswerRequest request) {
        String selected = request.selectedOption() == null
                ? "" : request.selectedOption().trim().toUpperCase();

        Question question = questionsRepository.findById(request.questionId())
                .orElseThrow(() -> new QuestionNotFoundException(request.questionId()));

        if (!selected.matches("[ABCD]")) {
            throw new IllegalArgumentException("Option must be A, B, C or D");
        }

        boolean correct = selected.equals(question.getCorrectOption());
        return new AnswerResponse(correct, question.getCorrectOption(), question.getExplanation());
    }

    public QuestionResponse toResponse(Question q){
        return new QuestionResponse(
                q.getId(),
                q.getType(),
                q.getText(),
                List.of(q.getOptionA(),q.getOptionB(),q.getOptionC(),q.getOptionD())
        );
    }
}
