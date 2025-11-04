package com.example.repository;


import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.quizapp.entity.Quiz;
import com.example.quizapp.repository.QuizRepository;
import com.example.quizapp.service.QuizService;

@ExtendWith(MockitoExtension.class)
class QuizRepositoryMockitoTest {

    @Mock
    private QuizRepository quizRepository;

    @InjectMocks
    private QuizService quizService; // assuming your service uses QuizRepository

    @Test
    void testFindByQuizname() {
        // given
        Quiz quiz = new Quiz();
        quiz.setId(1L);
        quiz.setQuizname("Java Basics");

        when(quizRepository.findByQuizname("Java Basics")).thenReturn(Optional.of(quiz));

        // when
        Optional<Quiz> result = quizRepository.findByQuizname("Java Basics");

        // then
        assertTrue(result.isPresent());
        assertEquals("Java Basics", result.get().getQuizname());
        verify(quizRepository, times(1)).findByQuizname("Java Basics");
    }
}
