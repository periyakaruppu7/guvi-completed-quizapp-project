package com.example.controller;


import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.Model;

import com.example.quizapp.controller.UserController;
import com.example.quizapp.entity.Quiz;
import com.example.quizapp.entity.User;
import com.example.quizapp.service.EmailService;
import com.example.quizapp.service.QuestionService;
import com.example.quizapp.service.QuizService;
import com.example.quizapp.service.UserService;

import jakarta.servlet.http.HttpSession;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private QuizService quizService;

    @Mock
    private EmailService emailService;

    @Mock
    private QuestionService questionService;

    @Mock
    private Model model;

    @Mock
    private HttpSession session;

    @InjectMocks
    private UserController userController;

    private User user;

    @BeforeEach
    void setup() {
        user = new User();
        user.setUsername("john");
        user.setPassword("12345");
        user.setEmail("john@example.com");
    }

    // ✅ Test 1: signup form view
    @Test
    void testSignupForm() {
        String viewName = userController.signupForm(model);
        assertEquals("signup", viewName);
        verify(model, times(1)).addAttribute(eq("user"), any(User.class));
    }

    // ✅ Test 2: register new user successfully
    @Test
    void testRegisterUserSuccess() {
        when(userService.findByUsername("john")).thenReturn(null);

        String view = userController.registerUser(user, model);

        verify(userService).saveUser(user);
        verify(emailService).sendSimpleEmail(
                eq("john@example.com"),
                contains("Registration Successful"),
                contains("Hi john"));
        assertEquals("redirect:/login?registered=true", view);
    }

    // ✅ Test 3: register user with existing username
    @Test
    void testRegisterUserDuplicate() {
        when(userService.findByUsername("john")).thenReturn(user);

        String view = userController.registerUser(user, model);

        verify(model).addAttribute(eq("error"), eq("Username already exists!"));
        verify(userService, never()).saveUser(any());
        assertEquals("signup", view);
    }

    // ✅ Test 4: login page view
    @Test
    void testLoginPage() {
        assertEquals("login", userController.loginPage());
    }

    // ✅ Test 5: login success
    @Test
    void testLoginUserSuccess() {
        when(userService.validateUser("john", "12345")).thenReturn(true);
        when(userService.findByUsername("john")).thenReturn(user);

        String result = userController.loginUser("john", "12345", session, model);

        verify(session).setAttribute("loggedInUser", user);
        assertEquals("redirect:/home", result);
    }

    // ✅ Test 6: login failure
    @Test
    void testLoginUserFailure() {
        when(userService.validateUser("john", "wrong")).thenReturn(false);

        String result = userController.loginUser("john", "wrong", session, model);

        verify(model).addAttribute("error", "Invalid username or password");
        assertEquals("login", result);
    }

    // ✅ Test 7: viewSite redirect if not logged in
    @Test
    void testViewSiteNotLoggedIn() {
        when(session.getAttribute("loggedInUser")).thenReturn(null);

        String result = userController.viewSite(model, session);

        assertEquals("redirect:/login", result);
    }

    // ✅ Test 8: viewSite when logged in
    @Test
    void testViewSiteLoggedIn() {
        when(session.getAttribute("loggedInUser")).thenReturn(user);
        List<Quiz> quizzes = List.of(new Quiz());
        when(quizService.getAllQuizzes()).thenReturn(quizzes);

        String result = userController.viewSite(model, session);

        verify(model).addAttribute("quizzes", quizzes);
        verify(model).addAttribute("user", user);
        assertEquals("home", result);
    }

    // ✅ Test 9: quiz submission score calculation
    @Test
    void testSubmitQuiz() {
        Long quizId = 1L;
        Map<String, String> params = new HashMap<>();
        params.put("1", "A");
        params.put("2", "B");

        when(questionService.calculateScore(eq(quizId), anyMap())).thenReturn(2);

        Quiz quiz = new Quiz();
        quiz.setQuizname("Test Quiz");
        when(quizService.getQuizById(quizId)).thenReturn(quiz);

        String view = userController.submitQuiz(quizId, params, model);

        verify(questionService).calculateScore(eq(quizId), anyMap());
        verify(model).addAttribute("score", 2);
        verify(model).addAttribute("total", 2);
        verify(model).addAttribute("quiz", quiz);
        assertEquals("quiz-score", view);
    }
}

