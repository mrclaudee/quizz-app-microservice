package com.mrclaudee.quizservice.controller;

import com.mrclaudee.quizservice.dto.QuestionDto;
import com.mrclaudee.quizservice.dto.QuizDto;
import com.mrclaudee.quizservice.dto.ResponseDto;
import com.mrclaudee.quizservice.service.QuizService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("quiz")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @PostMapping("/create")
    public ResponseEntity<String> createQuiz(@RequestBody QuizDto quizDto) {
        return quizService.create(quizDto.getCategoryName(), quizDto.getNumQuestions(), quizDto.getTitle());
    }

    @GetMapping("/get/{quizId}")
    public ResponseEntity<List<QuestionDto>> getQuizQuestions(@PathVariable int quizId) {
        return quizService.getById(quizId);
    }

    @PostMapping("submit")
    public ResponseEntity<Integer> submit(@RequestBody List<ResponseDto> responseDtos) {
        return quizService.calculateResult(responseDtos);
    }
}
