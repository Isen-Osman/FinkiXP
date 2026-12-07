package mk.com.finkixp.backend.web.controllers;

import mk.com.finkixp.backend.dto.CreateTaskDto;
import mk.com.finkixp.backend.dto.DisplayTaskDto;
import mk.com.finkixp.backend.model.domain.Subject;
import mk.com.finkixp.backend.model.domain.Task;
import mk.com.finkixp.backend.model.domain.User;
import mk.com.finkixp.backend.model.enums.Difficulty;
import mk.com.finkixp.backend.model.enums.SortOrder;
import mk.com.finkixp.backend.service.application.TaskApplicationService;
import mk.com.finkixp.backend.service.domain.SubjectService;
import mk.com.finkixp.backend.service.domain.TaskService;
import mk.com.finkixp.backend.service.domain.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskApplicationService taskApplicationService;
    private final SubjectService subjectService;
    private final UserService userService;
    private final TaskService taskService;

    public TaskController(
            TaskApplicationService taskApplicationService,
            SubjectService subjectService,
            UserService userService, TaskService taskService
    ) {
        this.taskApplicationService = taskApplicationService;
        this.subjectService = subjectService;
        this.userService = userService;
        this.taskService = taskService;
    }

    @GetMapping
    public List<DisplayTaskDto> getTasks(@AuthenticationPrincipal UserDetails userDetails) {
        return taskApplicationService.findAllTasks(usernameOf(userDetails));
    }


    @GetMapping("/by-difficulty")
    public ResponseEntity<List<DisplayTaskDto>> getTasksByDifficulty(
            @RequestParam String difficulty,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Difficulty enumDifficulty = Difficulty.valueOf(difficulty.toUpperCase());
            return ResponseEntity.ok(this.taskApplicationService.findByDifficulty(enumDifficulty, usernameOf(userDetails)));
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid difficulty value: " + difficulty);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<DisplayTaskDto> findById(@PathVariable Long id,
                                                   @AuthenticationPrincipal UserDetails userDetails) {
        return taskApplicationService.findTaskById(id, usernameOf(userDetails))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/edit/{id}")
    public ResponseEntity<DisplayTaskDto> update(
            @PathVariable Long id,
            @RequestBody CreateTaskDto createTaskDto
    ) {
        return taskApplicationService.update(id, createTaskDto).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (taskApplicationService.findTaskById(id).isPresent()) {
            taskApplicationService.delete(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/add")
    public ResponseEntity<DisplayTaskDto> addTask(
            @RequestBody CreateTaskDto createTaskDto,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        User user = userService.findByUsername(userDetails.getUsername());
        Subject subject = subjectService.findById(createTaskDto.subjectId())
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        DisplayTaskDto createdTask = taskApplicationService.createTask(createTaskDto, subject, user);
        return ResponseEntity.ok(createdTask);
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<DisplayTaskDto> completeTask(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());

        return ResponseEntity.ok(taskApplicationService.complete(id, user));
    }





    @GetMapping("/sorted")
    public ResponseEntity<List<DisplayTaskDto>> getTasksSortedByDifficulty(
            @RequestParam SortOrder sort,
            @AuthenticationPrincipal UserDetails userDetails) {
        String username = usernameOf(userDetails);
        List<DisplayTaskDto> tasks;

        switch (sort) {
            case EASY_FIRST -> tasks = taskApplicationService.findAllOrderByDifficultyAsc(username);
            case HARD_FIRST -> tasks = taskApplicationService.findAllOrderByDifficultyDesc(username);
            default -> tasks = taskApplicationService.findAllTasks(username);
        }

        return ResponseEntity.ok(tasks);
    }

    private String usernameOf(UserDetails userDetails) {
        return userDetails != null ? userDetails.getUsername() : null;
    }
}

