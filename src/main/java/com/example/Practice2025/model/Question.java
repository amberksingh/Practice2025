package com.example.Practice2025.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Entity
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @NotBlank(message = "question can't be blank")
    private String questionTitle;
    @NotBlank(message = "option1 can't be blank")
    private String option1;
    @NotBlank(message = "option2 can't be blank")
    private String option2;
    @NotBlank(message = "option3 can't be blank")
    private String option3;
    @NotBlank(message = "option4 can't be blank")
    private String option4;
    @NotBlank(message = "rightAnswer can't be blank")
    private String rightAnswer;
    @NotBlank(message = "difficultyLevel can't be blank")
    private String difficultyLevel;
    @NotBlank(message = "category can't be blank")
    private String category;
}
