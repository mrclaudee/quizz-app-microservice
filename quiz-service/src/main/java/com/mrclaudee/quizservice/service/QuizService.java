package com.mrclaudee.quizservice.service;

import com.mrclaudee.quizservice.dto.QuestionDto;
import com.mrclaudee.quizservice.dto.ResponseDto;
import com.mrclaudee.quizservice.feign.QuizInterface;
import com.mrclaudee.quizservice.model.Quiz;
import com.mrclaudee.quizservice.repository.QuizRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class QuizService {
    private final QuizRepo quizRepo;
    private final QuizInterface quizInterface;

    public QuizService(QuizRepo quizRepo, QuizInterface quizInterface) {
        this.quizRepo = quizRepo;
        this.quizInterface = quizInterface;
    }

    public ResponseEntity<String> create(String category, int numQ, String title) {
        try {
            List<Integer> questions = quizInterface.getQuestionsForQuiz(category, numQ).getBody();
            Quiz quiz = new Quiz();
            quiz.setTitle(title);
            quiz.setQuestionIds(questions);
            quizRepo.save(quiz);
            return new ResponseEntity<>("success", HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ResponseEntity<>("cannot create quiz", HttpStatus.BAD_REQUEST);
    }

    public ResponseEntity<List<QuestionDto>> getById(int quizId) {
        try {
            Optional<Quiz> quiz = quizRepo.findById(quizId);
            if (quiz.isPresent()) {
                List<Integer> questionIds = quiz.get().getQuestionIds();
                return quizInterface.getQuestionsFromId(questionIds);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ResponseEntity<>(new ArrayList<>(), HttpStatus.NOT_FOUND);
    }

    public ResponseEntity<Integer> calculateResult(List<ResponseDto> responseDtos) {
        return quizInterface.getScore(responseDtos);
    }
}
