package mk.com.finkixp.backend.web.controllers;

import mk.com.finkixp.backend.dto.ManageQuestionDto;
import mk.com.finkixp.backend.dto.QuestionInputDto;
import mk.com.finkixp.backend.dto.QuizResultDto;
import mk.com.finkixp.backend.dto.SubmitQuizDto;
import mk.com.finkixp.backend.dto.TakeQuestionDto;
import mk.com.finkixp.backend.model.domain.User;
import mk.com.finkixp.backend.model.enums.Role;
import mk.com.finkixp.backend.service.QuizService;
import mk.com.finkixp.backend.service.domain.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/tasks/{taskId}/quiz")
public class QuizController {

    private final QuizService quizService;
    private final UserService userService;

    public QuizController(QuizService quizService, UserService userService) {
        this.quizService = quizService;
        this.userService = userService;
    }

    @GetMapping
    public List<TakeQuestionDto> getQuiz(@PathVariable Long taskId) {
        return quizService.getQuiz(taskId);
    }

    @GetMapping("/manage")
    public List<ManageQuestionDto> getQuizForAdmin(
            @PathVariable Long taskId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        requireAdmin(userDetails);
        return quizService.getQuizForAdmin(taskId);
    }

    @PutMapping
    public ResponseEntity<Void> saveQuiz(
            @PathVariable Long taskId,
            @RequestBody List<QuestionInputDto> questions,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        requireAdmin(userDetails);
        try {
            quizService.saveQuiz(taskId, questions);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/submit")
    public ResponseEntity<QuizResultDto> submit(
            @PathVariable Long taskId,
            @RequestBody SubmitQuizDto submitQuizDto,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        User user = userService.findByUsername(userDetails.getUsername());
        try {
            return ResponseEntity.ok(quizService.submit(taskId, user, submitQuizDto));
        } catch (IllegalStateException exception) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    private void requireAdmin(UserDetails userDetails) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        User user = userService.findByUsername(userDetails.getUsername());
        if (user.getRole() != Role.ROLE_ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }
}
