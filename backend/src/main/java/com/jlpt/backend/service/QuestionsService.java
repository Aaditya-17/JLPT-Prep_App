package com.jlpt.backend.service;

import com.jlpt.backend.dto.*;
import com.jlpt.backend.entity.Attempt;
import com.jlpt.backend.entity.Question;
import com.jlpt.backend.entity.QuestionReport;
import com.jlpt.backend.entity.Review;
import com.jlpt.backend.exception.QuestionNotFoundException;
import com.jlpt.backend.repository.AttemptRepository;
import com.jlpt.backend.repository.QuestionReportRepository;
import com.jlpt.backend.repository.QuestionsRepository;
import com.jlpt.backend.repository.ReviewRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class QuestionsService {

    private final QuestionsRepository questionsRepository;
    private final AttemptRepository attemptRepository;
    private final ReviewRepository reviewRepository;
    private final QuestionReportRepository reportRepository;

    private static final int[] DAYS = {1, 3, 7};

    public QuestionsService(QuestionsRepository questionsRepository, AttemptRepository attemptRepository, ReviewRepository reviewRepository, QuestionReportRepository reportRepository){
        this.questionsRepository=questionsRepository;
        this.attemptRepository=attemptRepository;
        this.reviewRepository = reviewRepository;
        this.reportRepository = reportRepository;
    }

    public List<QuestionResponse> getAllQuestions(){
        return questionsRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public List<QuestionResponse> getAllReviewsDue(Long userId, LocalDate today) {
        List<Review> reviews = reviewRepository.findByUserIdAndNextReviewDateLessThanEqual(userId, today);

        return reviews.stream()
                .map(Review::getQuestion)
                .map(this::toResponse) // Replace with your DTO conversion
                .toList();
    }

    @Transactional
    public AnswerResponse checkAnswer(AnswerRequest request,Long userId) {
        String selected = request.selectedOption() == null
                ? "" : request.selectedOption().trim().toUpperCase();

        if (!selected.matches("[ABCD]")) {
            throw new IllegalArgumentException("Option must be A, B, C or D");
        }

        Question question = questionsRepository.findById(request.questionId())
                .orElseThrow(() -> new QuestionNotFoundException(request.questionId()));

        boolean correct = selected.equals(question.getCorrectOption());

        Optional<Review> review = reviewRepository.findByUserIdAndQuestionId(userId,question.getId());
        LocalDate answeredOn = LocalDate.now(ZoneId.of("Asia/Kolkata"));

        if(!correct){

            if(review.isEmpty()){
                Review nreview = new Review(userId,question,0,answeredOn.plusDays(DAYS[0]));
                reviewRepository.save(nreview);
            }else{
                Review nreview = review.get();
                nreview.setStage(0);
                nreview.setNextReviewDate(answeredOn.plusDays(DAYS[0]));
                reviewRepository.save(nreview);
            }


        }else if(review.isPresent() && !review.get().getNextReviewDate().isAfter(answeredOn)){
            Review existing = review.get();
            int nextStage = existing.getStage() + 1;

            if(nextStage>=DAYS.length){
                reviewRepository.delete(existing);
            }else{
                existing.setStage(nextStage);
                existing.setNextReviewDate(answeredOn.plusDays(DAYS[nextStage]));
                reviewRepository.save(existing);
            }
        }

        //Saving the attempt made by user
        Attempt attempt = new Attempt(userId,question,selected,correct,answeredOn);
        attemptRepository.save(attempt);

        return new AnswerResponse(correct, question.getCorrectOption(), question.getExplanation());
    }

    public QuestionResponse toResponse(Question q){
        return new QuestionResponse(
                q.getId(),
                q.getType(),
                q.getText(),
                q.getPassage(),
                List.of(q.getOptionA(),q.getOptionB(),q.getOptionC(),q.getOptionD())
        );
    }

    public ProgressResponse getProgress(Long userId){

        long daysPracticed = attemptRepository.countDaysPractised(userId);
        List<Object[]> topicStat = attemptRepository.topicStats(userId);
        List<TopicStat> topics = new ArrayList<>();

        for(Object[] row : topicStat){
            String type = String.valueOf(row[0]);
            long attempted = ((Number) row[1]).longValue();
            long correct   = ((Number) row[2]).longValue();

            int accuracy = Math.round((float) (100 * correct) / attempted);

            TopicStat ntopic = new TopicStat(type,attempted,accuracy);
            topics.add(ntopic);
        }

        return new ProgressResponse(daysPracticed,topics);
    }

    public void reportQuestion(long questionId,long userId,ReportRequest request){

        if(!questionsRepository.existsById(questionId)) throw new QuestionNotFoundException(questionId);

        QuestionReport report = new QuestionReport(userId,questionId,request.reason());

        reportRepository.save(report);
    }
}
