package com.jlpt.backend.repository;

import com.jlpt.backend.entity.Attempt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttemptRepository extends JpaRepository<Attempt,Long> {

}
