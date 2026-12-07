package mk.com.finkixp.backend.service;

import mk.com.finkixp.backend.dto.ManageQuestionDto;
import mk.com.finkixp.backend.dto.QuestionInputDto;
import mk.com.finkixp.backend.dto.QuestionResultDto;
import mk.com.finkixp.backend.dto.QuizResultDto;
import mk.com.finkixp.backend.dto.SubmitQuizDto;
import mk.com.finkixp.backend.dto.TakeQuestionDto;
import mk.com.finkixp.backend.model.domain.Question;
import mk.com.finkixp.backend.model.domain.QuestionOption;
import mk.com.finkixp.backend.model.domain.Task;
import mk.com.finkixp.backend.model.domain.TaskAttempt;
import mk.com.finkixp.backend.model.domain.User;
import mk.com.finkixp.backend.repository.QuestionRepository;
import mk.com.finkixp.backend.repository.TaskAttemptRepository;
import mk.com.finkixp.backend.repository.TaskRepository;
import mk.com.finkixp.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class QuizService {

    private final QuestionRepository questionRepository;
    private final TaskAttemptRepository taskAttemptRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public QuizService(QuestionRepository questionRepository,
                       TaskAttemptRepository taskAttemptRepository,
                       TaskRepository taskRepository,
                       UserRepository userRepository) {
        this.questionRepository = questionRepository;
        this.taskAttemptRepository = taskAttemptRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    public List<TakeQuestionDto> getQuiz(Long taskId) {
        return TakeQuestionDto.from(questionRepository.findByTaskIdOrderByOrderIndexAsc(taskId));
    }

    public List<ManageQuestionDto> getQuizForAdmin(Long taskId) {
        return ManageQuestionDto.from(questionRepository.findByTaskIdOrderByOrderIndexAsc(taskId));
    }

    @Transactional
    public void saveQuiz(Long taskId, List<QuestionInputDto> inputs) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found"));

        if (inputs == null) {
            throw new IllegalArgumentException("Quiz payload is missing");
        }

        questionRepository.deleteAll(questionRepository.findByTaskIdOrderByOrderIndexAsc(taskId));

        List<Question> questions = new ArrayList<>();
        int orderIndex = 0;

        for (QuestionInputDto input : inputs) {
            if (input.text() == null || input.text().isBlank()) {
                throw new IllegalArgumentException("Question text must not be empty");
            }
            if (input.options() == null || input.options().size() < 2) {
                throw new IllegalArgumentException("Each question must have at least two options");
            }
            long correctCount = input.options().stream().filter(QuestionInputDto.OptionInputDto::correct).count();
            if (correctCount != 1) {
                throw new IllegalArgumentException("Each question must have exactly one correct option");
            }

            Question question = new Question(task, input.text().trim(), input.explanation(), orderIndex++);
            for (QuestionInputDto.OptionInputDto optionInput : input.options()) {
                if (optionInput.text() == null || optionInput.text().isBlank()) {
                    throw new IllegalArgumentException("Option text must not be empty");
                }
                question.addOption(new QuestionOption(optionInput.text().trim(), optionInput.correct()));
            }
            questions.add(question);
        }

        questionRepository.saveAll(questions);
    }

    @Transactional
    public QuizResultDto submit(Long taskId, User user, SubmitQuizDto submitQuizDto) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found"));

        if (taskAttemptRepository.existsByUserAndTask(user, task)) {
            throw new IllegalStateException("Task already completed");
        }

        List<Question> questions = questionRepository.findByTaskIdOrderByOrderIndexAsc(taskId);
        if (questions.isEmpty()) {
            throw new IllegalArgumentException("Task has no quiz");
        }

        Map<Long, Long> answers = new HashMap<>();
        if (submitQuizDto != null && submitQuizDto.answers() != null) {
            for (SubmitQuizDto.AnswerDto answer : submitQuizDto.answers()) {
                if (answer.questionId() != null) {
                    answers.put(answer.questionId(), answer.optionId());
                }
            }
        }

        List<QuestionResultDto> results = new ArrayList<>();
        int correctAnswers = 0;

        for (Question question : questions) {
            Optional<QuestionOption> correctOption = question.getOptions().stream()
                    .filter(QuestionOption::isCorrect)
                    .findFirst();

            Long chosenId = answers.get(question.getId());
            QuestionOption chosen = question.getOptions().stream()
                    .filter(option -> option.getId().equals(chosenId))
                    .findFirst()
                    .orElse(null);

            boolean isCorrect = chosen != null && chosen.isCorrect();
            if (isCorrect) {
                correctAnswers++;
            }

            results.add(new QuestionResultDto(
                    question.getId(),
                    question.getText(),
                    isCorrect,
                    chosen != null ? chosen.getId() : null,
                    chosen != null ? chosen.getText() : null,
                    correctOption.map(QuestionOption::getId).orElse(null),
                    correctOption.map(QuestionOption::getText).orElse(null),
                    question.getExplanation()
            ));
        }

        int totalQuestions = questions.size();
        int scorePercent = (int) Math.round(correctAnswers * 100.0 / totalQuestions);
        int xpAwarded = (int) Math.round(task.getXp() * (correctAnswers / (double) totalQuestions));

        int xp = Optional.ofNullable(user.getXpPoints()).orElse(0) + xpAwarded;
        int level = Optional.ofNullable(user.getLevel()).orElse(1);
        int startingLevel = level;
        while (xp >= level * 100) {
            xp -= level * 100;
            level++;
        }

        user.setLevel(level);
        user.setXpPoints(xp);
        userRepository.save(user);

        task.setCompleted(true);
        taskRepository.save(task);

        taskAttemptRepository.save(new TaskAttempt(
                user, task, scorePercent, correctAnswers, totalQuestions, xpAwarded, LocalDateTime.now()
        ));

        return new QuizResultDto(
                scorePercent,
                correctAnswers,
                totalQuestions,
                xpAwarded,
                level > startingLevel,
                level,
                xp,
                results
        );
    }
}
