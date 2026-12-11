package com.jlpt.backend.repository;

import com.jlpt.backend.entity.Attempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AttemptRepository extends JpaRepository<Attempt,Long> {
    @Query("select count(distinct a.answeredOn) from Attempt a where a.userId = :userId")
    long countDaysPractised(@Param("userId") Long userId);

    @Query("""
       select a.question.type, count(a),
              sum(case when a.correct = true then 1 else 0 end)
       from Attempt a
       where a.userId = :userId
       group by a.question.type
       """)
    List<Object[]> topicStats(@Param("userId") Long userId);
}
