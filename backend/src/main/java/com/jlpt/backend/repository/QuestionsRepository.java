package com.jlpt.backend.repository;

import com.jlpt.backend.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionsRepository extends JpaRepository<Question,Long> {
}
