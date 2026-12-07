package mk.com.finkixp.backend.service.application;

import mk.com.finkixp.backend.repository.CompletedTaskRepository;
import mk.com.finkixp.backend.repository.TaskAttemptRepository;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class UserTaskProgressService {

    private final CompletedTaskRepository completedTaskRepository;
    private final TaskAttemptRepository taskAttemptRepository;

    public UserTaskProgressService(CompletedTaskRepository completedTaskRepository,
                                   TaskAttemptRepository taskAttemptRepository) {
        this.completedTaskRepository = completedTaskRepository;
        this.taskAttemptRepository = taskAttemptRepository;
    }

    public Set<Long> completedTaskIds(String username) {
        if (username == null) {
            return Set.of();
        }
        Set<Long> completedIds = new HashSet<>(completedTaskRepository.findCompletedTaskIdsByUsername(username));
        completedIds.addAll(taskAttemptRepository.findAttemptedTaskIdsByUsername(username));
        return completedIds;
    }
}
