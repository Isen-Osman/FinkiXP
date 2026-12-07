package mk.com.finkixp.backend.repository;

import mk.com.finkixp.backend.model.domain.Task;
import mk.com.finkixp.backend.model.domain.TaskAttempt;
import mk.com.finkixp.backend.model.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskAttemptRepository extends JpaRepository<TaskAttempt, Long> {

    boolean existsByUserAndTask(User user, Task task);
}
