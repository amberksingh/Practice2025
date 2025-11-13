package com.example.Practice2025.controller;

import com.example.Practice2025.dao.QuestionDAO;
import com.example.Practice2025.model.Question;
import com.example.Practice2025.service.QuestionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@Validated
// using this prints error stacktrace and give 500 for public Question fetchQuestionById(@Max (4) @PathVariable Integer id).
// Without this we get 400 and no stacktrace of error on console

//jakarta.validation.ConstraintViolationException: fetchQuestionById.id: must be less than or equal to 4..//for 7 value
//for invalid field for adding question for e.g empty option1 field, we still get 400, with or without this
@RequestMapping("/2025")
public class Controller {

    @Autowired
    QuestionService service;

    @Autowired
    QuestionDAO repo;

    @PostMapping("/addQuestion")
    public ResponseEntity<Question> addQuestion(@RequestBody @Valid Question question) {
        //CASE 1 : WITHOUT @RestControllerAdvice(exception handling) and WITHOUT @Validated
        //we get 400 in postman without @Validated
        //prints MethodArgumentNotValidException default message [option4 can't be blank]] issue on console but not stacktrace
        //@Valid is enough to reject request with or without @Validated at class level for @RequestBody field(e.g missing option1 field)
        //flow doesn't reach below sysout stmt and gets rejected before

        //CASE 2 : WITHOUT @RestControllerAdvice(exception handling) and WITH @Validated
        //no change for this scenario. same behaviour as above

        //CASE 3 : WITH @RestControllerAdvice(exception handling) and WITHOUT @Validated
        //400 in postman with {
        //    "option4": "option4 can't be blank"
        //}
        //reaches handler method and prints "Inside @RestControllerAdvice handleMethodArgumentNotValidException() method"

        //CASE 4 : WITH @RestControllerAdvice(exception handling) and WITH @Validated
        //same as above CASE 3

        System.out.println("Inside addQuestion() controller");

        return service.addQuestion(question);
    }

    //postDummy
    @PostMapping("/post")
    public ResponseEntity<Question> post(@RequestBody @Valid Question question) {
        System.out.println("inside /post");
        return new ResponseEntity<>(repo.save(question), CREATED);
    }

    //PUT /put/{id} with existing ID → update row.
    //
    //PUT /put/{id} with new ID → insert new row.

    //POST = create new row (id auto-generated).
    //
    //PUT with same ID once = update existing row.
    //
    //PUT with same ID again = another update, but nothing changes.
    //
    //That’s why you see no error. This is correct behavior in both H2 and MySQL.
    @PutMapping("/put/{id}")
    public ResponseEntity<Question> put(@PathVariable String id, @RequestBody @Valid Question question) {
        System.out.println("inside /put");
//        Optional<Question> question1 = repo.findById(Integer.valueOf(id));
//        if (question1.isPresent()) {
//            System.out.println("Found ID : ");
//            question.setId(Integer.valueOf(id));
//            return new ResponseEntity<>(repo.save(question), CREATED);
//        }
//        System.out.println("NOT Found ID : ");
        question.setId(Integer.valueOf(id));
        return new ResponseEntity<>(repo.save(question), CREATED);
    }

    @PostMapping("/addMultipleQuestions")
    public ResponseEntity<List<Question>> addMultipleQuestions(@RequestBody List<@Valid Question> questions) {
        //CASE : WITHOUT @RestControllerAdvice(exception handling) and WITHOUT @Validated
        //we get 400 in postman without @Validated
        //nothing printed on console

        //CASE : WITHOUT @RestControllerAdvice(exception handling) and WITH @Validated
        //jakarta.validation.ConstraintViolationException: addMultipleQuestions.questions[0].option3: option3 can't be blank
        //500 in postman

        //CASE : WITH @RestControllerAdvice(exception handling) and WITHOUT @Validated
        //same as CASE 1

        //CASE : WITH @RestControllerAdvice(exception handling) and WITH @Validated
        //400 in postman with {
        //    "addMultipleQuestions.questions[0].option3": "option3 can't be blank"
        //}
        //reaches handler method and prints "Inside @RestControllerAdvice handleConstraintViolationException() method"
        System.out.println("Inside addMultipleQuestions() controller");

        return service.addMultipleQuestions(questions);
    }

    @GetMapping("/fetchQuestionById/{id}")
    public ResponseEntity<Question> fetchQuestionById(@Max(4) @PathVariable Integer id) {
        //CASE 1 : WITHOUT @RestControllerAdvice(exception handling) and WITHOUT @Validated
        //we get 400 in postman without @Validated
        //nothing printed on console
        //flow doesn't reach below sysout stmt and gets rejected before

        //CASE 2: WITHOUT @RestControllerAdvice(exception handling) and WITH @Validated
        //500 in postman and prints stacktrace like below
        //jakarta.validation.ConstraintViolationException: fetchQuestionById.id: must be less than or equal to 4

        //CASE 3: WITH @RestControllerAdvice(exception handling) and WITHOUT @Validated
        //same as CASE 1

        //CASE 4 : WITH @RestControllerAdvice(exception handling) and WITH @Validated
        //400 in postman with {
        //    "fetchQuestionById.id": "must be less than or equal to 4"
        //}
        ///reaches handler method and prints "Inside @RestControllerAdvice handleConstraintViolationException() method"
        System.out.println("Inside fetchQuestionById() controller");

        return service.fetchQuestionById(id);
    }

//    @DeleteMapping("/deleteQuestionById/{id}")
//    public ResponseEntity<Void> deleteQuestionById(@PathVariable("id") Integer value) {
//    ...
//    }

    @DeleteMapping("/deleteQuestionById/{id}")
    public ResponseEntity<Void> deleteQuestionById(@PathVariable Integer id) {
        System.out.println("Inside deleteQuestionById() controller");

        return service.deleteQuestionById(id);
    }

    @GetMapping("/fetchAllQuestions")
    public ResponseEntity<List<Question>> fetchAllQuestions() {
        System.out.println("Inside fetchAllQuestions() controller");
        return service.fetchAllQuestions();
    }

    @GetMapping("/fetchQuestionsByCategory/{category}")
    public ResponseEntity<List<Question>> fetchQuestionsByCategory(@PathVariable String category) {
        System.out.println("Inside fetchQuestionsByCategory() controller");
        return service.fetchQuestionsByCategory(category);
    }

    //What actually happens:
    //JPA checks if the primary key (id) is set.
    //
    //If yes, it assumes this is an existing record.
    //
    //So it does not run INSERT, but instead runs UPDATE.
    //
    //✅ Example:
    //sql
    //Copy
    //Edit
    //-- Instead of this:
    //INSERT INTO users (id, name, email) VALUES (5, 'John', 'john@gmail.com');
    //
    //-- You get something like:
    //UPDATE users SET name='John', email='john@gmail.com' WHERE id=5;
    @PutMapping("/updateQuestion/{id}")
    public ResponseEntity<Question> updateQuestionById(@PathVariable String id, @RequestBody @Valid Question question) {
        System.out.println("Inside updateQuestion() - PUT controller");
        return service.updateQuestionById(id, question);
    }


    //If you design PATCH as set fields to specific values, it will be idempotent.
    //
    //If you design PATCH as increment, append, add item, it will be non-idempotent.
    @PatchMapping(("/updateQuestion/{id}"))
    public ResponseEntity<Question> updateQuestionByField(@PathVariable String id, @RequestBody Map<String, Object> fields) {
        System.out.println("Inside updateQuestion() - PATCH controller");
        return service.updateQuestionByField(id, fields);
    }
}
