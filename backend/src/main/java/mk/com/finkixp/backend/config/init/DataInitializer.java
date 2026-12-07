package mk.com.finkixp.backend.config.init;

import jakarta.annotation.PostConstruct;
import mk.com.finkixp.backend.model.domain.Question;
import mk.com.finkixp.backend.model.domain.QuestionOption;
import mk.com.finkixp.backend.model.domain.Subject;
import mk.com.finkixp.backend.model.domain.Task;
import mk.com.finkixp.backend.model.domain.User;
import mk.com.finkixp.backend.model.enums.Difficulty;
import mk.com.finkixp.backend.model.enums.Role;
import mk.com.finkixp.backend.repository.QuestionRepository;
import mk.com.finkixp.backend.repository.SubjectRepository;
import mk.com.finkixp.backend.repository.TaskRepository;
import mk.com.finkixp.backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SubjectRepository subjectRepository;
    private final TaskRepository taskRepository;
    private final QuestionRepository questionRepository;

    public DataInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            SubjectRepository subjectRepository,
            TaskRepository taskRepository,
            QuestionRepository questionRepository
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.subjectRepository = subjectRepository;
        this.taskRepository = taskRepository;
        this.questionRepository = questionRepository;
    }

    @PostConstruct
    public void init() {
        User admin = seedUsers();
        seedSubjectsAndTasks(admin);
        seedQuizzes();
    }

    private User seedUsers() {
        User admin = createUserIfMissing(new User(
                "admin",
                passwordEncoder.encode("admin"),
                "Admin",
                "Admin",
                Role.ROLE_ADMIN
        ));

        createUserIfMissing(new User(
                "john",
                passwordEncoder.encode("john"),
                "John",
                "Test",
                Role.ROLE_MECHANIC
        ));

        createUserIfMissing(new User(
                "user",
                passwordEncoder.encode("user"),
                "User",
                "User",
                Role.ROLE_USER
        ));

        return admin;
    }

    private void seedSubjectsAndTasks(User admin) {
        if (subjectRepository.count() > 0 || taskRepository.count() > 0) {
            return;
        }

        Subject oop = new Subject("ООП");
        Subject aok = new Subject("АОК");
        Subject sp = new Subject("СП");
        Subject os = new Subject("ОС");
        Subject bnp = new Subject("БнП");
        Subject vp = new Subject("ВП");
        Subject nvd = new Subject("НвД");
        Subject dnick = new Subject("ДНИЧК");
        Subject emt = new Subject("ЕМТ");

        subjectRepository.saveAll(List.of(oop, aok, sp, os, bnp, vp, nvd, dnick, emt));

        Task oopTask = new Task(
                "Наследување во Java",
                "Напиши пример за наследување и полиморфизам во ООП",
                oop,
                admin,
                Difficulty.MEDIUM

        );

        Task aokTask = new Task(
                "Вежби за машински јазик",
                "Реши 5 задачи за адресирање и инструкции",
                aok,
                admin,
                Difficulty.EASY

        );

        Task spTask = new Task(
                "Процеси и нишки",
                "Направи кратка презентација за процеси и нитки во СП",
                sp,
                admin,
                Difficulty.EASY

        );

        Task osTask = new Task(
                "Вовед во Linux",
                "Инсталирај виртуелна машина со Ubuntu и пробај 10 основни команди",
                os,
                admin,
                Difficulty.MEDIUM
        );

        Task bnpTask = new Task(
                "Финансиска анализа",
                "Реши задача за биланс на состојба од минат испит",
                bnp,
                admin,
                Difficulty.HARD
        );

        Task vpTask = new Task(
                "Генератор на слики",
                "Креирај мал проект во OpenCV за препознавање форми",
                vp,
                admin,
                Difficulty.HARD
        );

        Task nvdTask = new Task(
                "Мини вежба со WebGL",
                "Пробај едноставен пример со WebGL во браузер",
                nvd,
                admin,
                Difficulty.HARD
        );

        Task dnickTask = new Task(
                "Алгоритам за распоредување",
                "Имплементирај Round-Robin распоредувач",
                dnick,
                admin,
                Difficulty.EASY

        );

        Task emtTask = new Task(
                "Тестирање на аналогно коло",
                "Симулирај RC филтер во Multisim",
                emt,
                admin,
                Difficulty.MEDIUM
        );

        taskRepository.saveAll(List.of(oopTask, aokTask, spTask, osTask, bnpTask, vpTask, nvdTask, dnickTask, emtTask));
    }

    private void seedQuizzes() {
        if (questionRepository.count() > 0) {
            return;
        }

        taskRepository.findAll().forEach(task -> {
            if ("Наследување во Java".equals(task.getName())) {
                questionRepository.saveAll(javaQuiz(task));
            } else if ("Вежби за машински јазик".equals(task.getName())) {
                questionRepository.saveAll(assemblyQuiz(task));
            }
        });
    }

    private List<Question> javaQuiz(Task task) {
        return List.of(
                question(task,
                        "Што овозможува наследувањето во Java?",
                        "Наследувањето овозможува повторна употреба на код и преиспишување на методи.",
                        0,
                        "Преиспишување на методи и повторна употреба на код",
                        "Автоматско управување со меморија",
                        "Повеќекратно наследување на класи"),
                question(task,
                        "Кој клучен збор се користи за наследување на класа?",
                        null,
                        1,
                        "extends",
                        "implements",
                        "inherits"),
                question(task,
                        "Што е полиморфизам?",
                        "Полиморфизмот дозволува истиот метод да се однесува различно во различни класи.",
                        2,
                        "Истиот метод да се однесува различно во различни класи",
                        "Копирање на објекти",
                        "Заклучување на нишки")
        );
    }

    private List<Question> assemblyQuiz(Task task) {
        return List.of(
                question(task,
                        "Што претставува регистарот во процесорот?",
                        "Регистрите се мали, многу брзи локации за чување на податоци во процесорот.",
                        0,
                        "Мала брза меморија во процесорот",
                        "Трајна меморија за фајлови",
                        "Мрежен уред"),
                question(task,
                        "Што прави инструкцијата MOV?",
                        "MOV преместува податоци од еден во друг регистар или мемориска локација.",
                        1,
                        "Преместува податоци",
                        "Множи два броја",
                        "Скока на адреса")
        );
    }

    private Question question(Task task, String text, String explanation, int orderIndex,
                              String correctOption, String... wrongOptions) {
        Question question = new Question(task, text, explanation, orderIndex);
        question.addOption(new QuestionOption(correctOption, true));
        for (String wrongOption : wrongOptions) {
            question.addOption(new QuestionOption(wrongOption, false));
        }
        return question;
    }

    private User createUserIfMissing(User user) {
        return userRepository.findByUsername(user.getUsername())
                .orElseGet(() -> userRepository.save(user));
    }

}
