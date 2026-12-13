package com.jlpt.backend.entity;
//Entity QuestionReport, table question_reports: id, userId, questionId (a plain Long is fine here), reason (length 500),
// and createdAt (a LocalDateTime set when you save).

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "question_reports")
public class QuestionReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private long userId;

    private long questionId;

    @Column(length = 500)
    private String reason;

    private LocalDateTime createdAt;

    public QuestionReport(){}


    public QuestionReport(long userId, long questionId, String reason) {
        this.userId = userId;
        this.questionId = questionId;
        this.reason = reason;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(long questionId) {
        this.questionId = questionId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
