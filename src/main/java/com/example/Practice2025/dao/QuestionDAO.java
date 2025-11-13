package com.example.Practice2025.dao;

import com.example.Practice2025.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionDAO extends JpaRepository<Question, Integer> {

    /**
     * @param category
     * @return
     */
    List<Question> findByCategory(String category);

    /**
     * @param category
     * @return
     */
    Boolean existsByCategory(String category);
}
