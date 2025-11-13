package com.example.Practice2025.service;

import com.example.Practice2025.dao.QuestionDAO;
import com.example.Practice2025.model.Question;
import jdk.jshell.Snippet;
import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus.*;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

//import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.*;

@Service
public class QuestionService {

    @Autowired
    QuestionDAO dao;

    //case 1: if GlobalExceptionHandler i.e @RestControllerAdvice is present along with @Valid on object parameter,
    // then flow will not reach the below catch block.
    //It will return from there itself as it is caught there
    //MethodArgumentNotValidException- works with @RequestBody object

    //irrespective of @Validated
    //case 2: If @Valid is not there, then only the flow proceeds and reaches here and flow reaches the below catch
    //and handled individually for each method rather than being handled globally
    //jakarta.validation.ConstraintViolationException: Validation failed for classes
    //generally for @PathVariable and @RequestParameter
    public ResponseEntity<Question> addQuestion(Question question) {
        System.out.println("Inside addQuestion() service");
        try {
            return new ResponseEntity<>(dao.save(question), CREATED);
        } catch (Exception e) {
            System.out.println("Exception occurred : inside catch of addQuestion()");
            e.printStackTrace();
        }
        return new ResponseEntity<>(new Question(), BAD_REQUEST);
    }

    public ResponseEntity<List<Question>> addMultipleQuestions(List<Question> questions) {
        System.out.println("Inside addMultipleQuestions() service");
        try {
            return new ResponseEntity<>(dao.saveAll(questions), CREATED);
        } catch (Exception e) {
            System.out.println("Exception occurred inside catch of addMultipleQuestions()");
            e.printStackTrace();
        }
        return new ResponseEntity<>(new ArrayList<>(), BAD_REQUEST);
    }


    public ResponseEntity<Question> fetchQuestionById(Integer id) {
        System.out.println("Inside fetchQuestionById() service");
        Optional<Question> question = dao.findById(id);
        Supplier<ResponseEntity<Question>> supplier = () -> ResponseEntity.notFound().build();
        //return question.map(ResponseEntity::ok).orElseGet(supplier);//use below if want to log some data
        return question.map(x -> {
                    System.out.println("Found Question By Id");
                    return ResponseEntity.ok(x);
                })
                .orElseGet(() -> {
                    System.out.println("Question NOT FOUND");
                    return ResponseEntity.notFound().build();
                });
//When you use method reference like ResponseEntity::ok, you can't directly inject extra logic like logging.
//
//But no worries — you can replace the method reference with a lambda to log before returning the response. It’s super simple:


//        if (question.isPresent()) {
//            System.out.println("Found Question By Id");
//            return ResponseEntity.ok(question.get());
//            //return question.map(x -> ResponseEntity.ok(x)).orElseGet(() -> ResponseEntity.notFound().build());
//            //return question.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
//        } else {
//            System.out.println("Question NOT FOUND");
//            return ResponseEntity.notFound().build();
//        }
    }


    //    public void deleteQuestionById(Integer id) {
//        System.out.println("Inside deleteQuestionById() service");
//        dao.deleteById(id);
//    }
    public ResponseEntity<Void> deleteQuestionById(Integer id) {
        System.out.println("Inside deleteQuestionById() service");
        if (!dao.existsById(id)) {
            System.out.println("Deletion Unsuccessfull");
            return ResponseEntity.notFound().build();
        }
        dao.deleteById(id);//if id not found but valid int value, nothing happens. no breaking
        System.out.println("Deletion successfull");
        //return new ResponseEntity<>(NO_CONTENT);
        return ResponseEntity.noContent().build();
    }

    public ResponseEntity<List<Question>> fetchAllQuestions() {
        System.out.println("Inside fetchAllQuestions() service");
        return ResponseEntity.ok(dao.findAll());
    }

    //    public List<Question> fetchQuestionsByCategory(String category) {
//        System.out.println("Inside fetchQuestionsByCategory() service");
//        return dao.findByCategory(category);
//    }
    public ResponseEntity<List<Question>> fetchQuestionsByCategory(String category) {
        System.out.println("Inside fetchQuestionsByCategory() service");
        if (!dao.existsByCategory(category)) {
            System.out.println("Invalid category");
            return ResponseEntity.notFound().build();
        }
        System.out.println("Valid category. Fetch successfull");
        return ResponseEntity.ok(dao.findByCategory(category));
    }

    //put
//    public Question updateQuestionById(String id, Question question) {
//        System.out.println("Inside updateQuestionById() service - PUT service");
//        Optional<Question> question1 = dao.findById(Integer.valueOf(id));
//        if (question1.isPresent()) {
//            System.out.println("Found question By ID to update - PUT service");
//            Question question2 = question1.get();
//            question2.setQuestionTitle(question.getQuestionTitle());
//            question2.setCategory(question.getCategory());
//            question2.setOption1(question.getOption1());
//            question2.setOption2(question.getOption2());
//            question2.setOption3(question.getOption3());
//            question2.setOption4(question.getOption4());
//            question2.setDifficultyLevel(question.getDifficultyLevel());
//            question2.setRightAnswer(question.getRightAnswer());
//            return dao.save(question2);
//        } else {
//            System.out.println("NOT FOUND - question By ID to update - PUT service");
//            return null;
//        }
//    }

    //put
    public ResponseEntity<Question> updateQuestionById(String id, Question question) {
        System.out.println("Inside updateQuestionById() service - PUT service");
        Optional<Question> question1 = dao.findById(Integer.valueOf(id));
        if (question1.isPresent()) {
            System.out.println("Found question By ID to update - PUT service");
            Question question2 = question1.get();
            question2.setQuestionTitle(question.getQuestionTitle());
            question2.setCategory(question.getCategory());
            question2.setOption1(question.getOption1());
            question2.setOption2(question.getOption2());
            question2.setOption3(question.getOption3());
            question2.setOption4(question.getOption4());
            question2.setDifficultyLevel(question.getDifficultyLevel());
            question2.setRightAnswer(question.getRightAnswer());
            return ResponseEntity.ok(dao.save(question2));
        } else {
            System.out.println("NOT FOUND - question By ID to update - PUT service");
            return ResponseEntity.notFound().build();
        }
    }

    //patch
    public ResponseEntity<Question> updateQuestionByField(String id, Map<String, Object> fields) {
        System.out.println("Inside updateQuestionByField() service - PATCH service");
        Optional<Question> question1 = dao.findById(Integer.valueOf(id));
        if (question1.isPresent()) {
            System.out.println("Found question By ID to update fields - PATCH service");
            fields.forEach((key, value) -> {
                Field field = ReflectionUtils.findField(Question.class, key);
                field.setAccessible(true);
                ReflectionUtils.setField(field, question1.get(), value);
            });
            return ResponseEntity.ok(dao.save(question1.get()));
        } else {
            System.out.println("NOT FOUND - question By ID to update fields - PATCH service");
            return ResponseEntity.notFound().build();
        }
    }
}
