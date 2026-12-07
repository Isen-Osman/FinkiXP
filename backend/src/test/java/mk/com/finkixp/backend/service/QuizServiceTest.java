package mk.com.finkixp.backend.service;

import mk.com.finkixp.backend.dto.QuestionInputDto;
import mk.com.finkixp.backend.dto.QuizResultDto;
import mk.com.finkixp.backend.dto.SubmitQuizDto;
import mk.com.finkixp.backend.model.domain.Question;
import mk.com.finkixp.backend.model.domain.QuestionOption;
import mk.com.finkixp.backend.model.domain.Subject;
import mk.com.finkixp.backend.model.domain.Task;
import mk.com.finkixp.backend.model.domain.TaskAttempt;
import mk.com.finkixp.backend.model.domain.User;
import mk.com.finkixp.backend.model.enums.Difficulty;
import mk.com.finkixp.backend.repository.QuestionRepository;
import mk.com.finkixp.backend.repository.TaskAttemptRepository;
import mk.com.finkixp.backend.repository.TaskRepository;
import mk.com.finkixp.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private TaskAttemptRepository taskAttemptRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private QuizService quizService;

    private Task task;
    private User user;
    private Question firstQuestion;
    private Question secondQuestion;

    @BeforeEach
    void setUp() {
        task = new Task("Task", "Description", false, new Subject("Subject"), Difficulty.MEDIUM);
        task.setId(5L);
        task.setXp(100);

        user = new User("user", "password", "Name", "Surname");
        user.setLevel(1);
        user.setXpPoints(90);

        firstQuestion = question(1L, 10L, 11L);
        secondQuestion = question(2L, 20L, 21L);
    }

    @Test
    void submitAwardsProportionalXpAndLevelsUp() {
        when(taskRepository.findById(5L)).thenReturn(Optional.of(task));
        when(taskAttemptRepository.existsByUserAndTask(user, task)).thenReturn(false);
        when(questionRepository.findByTaskIdOrderByOrderIndexAsc(5L))
                .thenReturn(List.of(firstQuestion, secondQuestion));

        SubmitQuizDto submit = new SubmitQuizDto(List.of(
                new SubmitQuizDto.AnswerDto(1L, 10L),
                new SubmitQuizDto.AnswerDto(2L, 21L)
        ));

        QuizResultDto result = quizService.submit(5L, user, submit);

        assertEquals(50, result.scorePercent());
        assertEquals(1, result.correctAnswers());
        assertEquals(2, result.totalQuestions());
        assertEquals(50, result.xpAwarded());
        assertTrue(result.leveledUp());
        assertEquals(2, result.level());
        assertEquals(40, result.xpPoints());
        assertTrue(result.results().get(0).correct());
        assertFalse(result.results().get(1).correct());
        assertEquals(20L, result.results().get(1).correctOptionId());
        assertEquals(2, user.getLevel());
        assertEquals(40, user.getXpPoints());
        verify(userRepository).save(user);
        verify(taskAttemptRepository).save(any(TaskAttempt.class));
    }

    @Test
    void submitWithNoAnswersScoresZero() {
        when(taskRepository.findById(5L)).thenReturn(Optional.of(task));
        when(taskAttemptRepository.existsByUserAndTask(user, task)).thenReturn(false);
        when(questionRepository.findByTaskIdOrderByOrderIndexAsc(5L))
                .thenReturn(List.of(firstQuestion));

        QuizResultDto result = quizService.submit(5L, user, new SubmitQuizDto(null));

        assertEquals(0, result.scorePercent());
        assertEquals(0, result.correctAnswers());
        assertEquals(0, result.xpAwarded());
        assertFalse(result.leveledUp());
        assertEquals(1, result.level());
        assertEquals(90, result.xpPoints());
        assertTrue(result.results().stream().noneMatch(r -> r.chosenOptionId() != null));
    }

    @Test
    void submitFailsWhenTaskAlreadyAttempted() {
        when(taskRepository.findById(5L)).thenReturn(Optional.of(task));
        when(taskAttemptRepository.existsByUserAndTask(user, task)).thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> quizService.submit(5L, user, new SubmitQuizDto(List.of())));

        verify(taskAttemptRepository, never()).save(any());
        verifyNoInteractions(questionRepository);
    }

    @Test
    void submitFailsWhenTaskHasNoQuiz() {
        when(taskRepository.findById(5L)).thenReturn(Optional.of(task));
        when(taskAttemptRepository.existsByUserAndTask(user, task)).thenReturn(false);
        when(questionRepository.findByTaskIdOrderByOrderIndexAsc(5L)).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class,
                () -> quizService.submit(5L, user, new SubmitQuizDto(List.of())));

        verify(taskAttemptRepository, never()).save(any());
    }

    @Test
    void submitFailsWhenTaskDoesNotExist() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> quizService.submit(99L, user, new SubmitQuizDto(List.of())));
    }

    @Test
    @SuppressWarnings("unchecked")
    void saveQuizStoresQuestionsWithOptions() {
        when(taskRepository.findById(5L)).thenReturn(Optional.of(task));
        when(questionRepository.findByTaskIdOrderByOrderIndexAsc(5L)).thenReturn(List.of());

        QuestionInputDto input = new QuestionInputDto("What is 2 + 2?", "Basic math", List.of(
                new QuestionInputDto.OptionInputDto("4", true),
                new QuestionInputDto.OptionInputDto("5", false)
        ));

        quizService.saveQuiz(5L, List.of(input));

        ArgumentCaptor<List<Question>> captor = ArgumentCaptor.forClass(List.class);
        verify(questionRepository).saveAll(captor.capture());
        List<Question> saved = captor.getValue();
        assertEquals(1, saved.size());
        assertEquals("What is 2 + 2?", saved.get(0).getText());
        assertEquals(2, saved.get(0).getOptions().size());
    }

    @Test
    void saveQuizRejectsQuestionWithoutExactlyOneCorrectOption() {
        when(taskRepository.findById(5L)).thenReturn(Optional.of(task));

        QuestionInputDto input = new QuestionInputDto("Bad question", null, List.of(
                new QuestionInputDto.OptionInputDto("A", true),
                new QuestionInputDto.OptionInputDto("B", true)
        ));

        assertThrows(IllegalArgumentException.class, () -> quizService.saveQuiz(5L, List.of(input)));

        verify(questionRepository, never()).saveAll(any());
    }

    @Test
    void saveQuizRejectsMissingPayload() {
        when(taskRepository.findById(5L)).thenReturn(Optional.of(task));

        assertThrows(IllegalArgumentException.class, () -> quizService.saveQuiz(5L, null));

        verify(questionRepository, never()).saveAll(any());
    }

    private static Question question(long id, long correctOptionId, long wrongOptionId) {
        Question question = new Question(new Task(), "Question " + id, "Explanation " + id, (int) (id - 1));
        question.setId(id);
        QuestionOption correct = new QuestionOption("Correct " + id, true);
        correct.setId(correctOptionId);
        QuestionOption wrong = new QuestionOption("Wrong " + id, false);
        wrong.setId(wrongOptionId);
        question.addOption(correct);
        question.addOption(wrong);
        return question;
    }
}
