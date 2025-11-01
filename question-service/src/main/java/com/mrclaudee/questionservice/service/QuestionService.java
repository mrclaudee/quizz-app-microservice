package com.mrclaudee.questionservice.service;

import com.mrclaudee.questionservice.dto.QuestionDto;
import com.mrclaudee.questionservice.dto.ResponseDto;
import com.mrclaudee.questionservice.model.Question;
import com.mrclaudee.questionservice.repository.QuestionRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class QuestionService {
    private final QuestionRepo questionRepo;

    public QuestionService(QuestionRepo questionRepo) {
        this.questionRepo = questionRepo;
    }

    public ResponseEntity<List<Question>> getAllQuestions() {
        try {
            return new ResponseEntity<>(questionRepo.findAll(), HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ResponseEntity<>(new ArrayList<>(), HttpStatus.BAD_REQUEST);
    }

    public ResponseEntity<List<Question>> getQuestionsByCategory(String category) {
        try {
            return new ResponseEntity<>(questionRepo.findAllByCategory(category), HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ResponseEntity<>(new ArrayList<>(), HttpStatus.BAD_REQUEST);
    }

    public ResponseEntity<String> save(Question question) {
        try {
            questionRepo.save(question);
            return new ResponseEntity<>("success", HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ResponseEntity<>("cannot save question", HttpStatus.BAD_REQUEST);
    }

    public ResponseEntity<String> deleteById(Integer id) {
        try {
            questionRepo.deleteById(id);
            return new ResponseEntity<>("success", HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ResponseEntity<>("cannot delete question", HttpStatus.BAD_REQUEST);
    }

    public ResponseEntity<List<Integer>> getQuestionsForQuiz(String categoryName, Integer numQuestions) {
        try {
            List<Integer> questions = questionRepo.findRandomQuestionsByCategory(categoryName, numQuestions);
            return new ResponseEntity<>(questions, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ResponseEntity<>(new ArrayList<>(), HttpStatus.BAD_REQUEST);
    }

    public ResponseEntity<List<QuestionDto>> getQuestionsFromId(List<Integer> questionsIds) {
        List<QuestionDto> dtos = new ArrayList<>();
        try {
            for (Integer id: questionsIds) {
                if (questionRepo.findById(id).isPresent()) {
                    Question question = questionRepo.findById(id).get();
                    QuestionDto dto = new QuestionDto();
                    dto.setId(question.getId());
                    dto.setQuestionTitle(question.getQuestionTitle());
                    dto.setOption1(question.getOption1());
                    dto.setOption2(question.getOption2());
                    dto.setOption3(question.getOption3());
                    dto.setOption4(question.getOption4());
                    dtos.add(dto);
                }
            }

            return new ResponseEntity<>(dtos, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ResponseEntity<>(dtos, HttpStatus.BAD_REQUEST);
    }

    public ResponseEntity<Integer> getScore(List<ResponseDto> quizResponseDtos) {
        try {
            int right = 0;
            for (ResponseDto responseDto: quizResponseDtos) {
                Question question = questionRepo.findById(responseDto.getId()).get();
                if (question.getRightAnswer().equals(responseDto.getResponse()))
                    right++;
            }
            return new ResponseEntity<>(right, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ResponseEntity<>(0, HttpStatus.BAD_REQUEST);
    }
}
