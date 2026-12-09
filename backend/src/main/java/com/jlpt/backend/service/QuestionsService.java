package com.jlpt.backend.service;

import com.jlpt.backend.dto.AnswerRequest;
import com.jlpt.backend.dto.AnswerResponse;
import com.jlpt.backend.dto.QuestionResponse;
import com.jlpt.backend.entity.Attempt;
import com.jlpt.backend.entity.Question;
import com.jlpt.backend.exception.QuestionNotFoundException;
import com.jlpt.backend.repository.AttemptRepository;
import com.jlpt.backend.repository.QuestionsRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
public class QuestionsService {

    private final QuestionsRepository questionsRepository;
    private final AttemptRepository attemptRepository;

    public QuestionsService(QuestionsRepository questionsRepository,AttemptRepository attemptRepository){
        this.questionsRepository=questionsRepository;
        this.attemptRepository=attemptRepository;
    }

    public List<QuestionResponse> getAllQuestions(){
        return questionsRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public AnswerResponse checkAnswer(AnswerRequest request,Long userId) {
        String selected = request.selectedOption() == null
                ? "" : request.selectedOption().trim().toUpperCase();

        Question question = questionsRepository.findById(request.questionId())
                .orElseThrow(() -> new QuestionNotFoundException(request.questionId()));

        if (!selected.matches("[ABCD]")) {
            throw new IllegalArgumentException("Option must be A, B, C or D");
        }

        boolean correct = selected.equals(question.getCorrectOption());

        //Saving the attempt made by user
        LocalDate answeredOn = LocalDate.now(ZoneId.of("Asia/Kolkata"));
        Attempt attempt = new Attempt(userId,question,selected,correct,answeredOn);
        attemptRepository.save(attempt);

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
