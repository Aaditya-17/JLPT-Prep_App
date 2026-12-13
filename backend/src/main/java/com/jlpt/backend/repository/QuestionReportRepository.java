package com.jlpt.backend.repository;

import com.jlpt.backend.entity.QuestionReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionReportRepository extends JpaRepository<QuestionReport,Long> {
}
