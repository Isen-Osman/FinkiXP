package mk.com.finkixp.backend.repository;

import mk.com.finkixp.backend.model.domain.Task;
import mk.com.finkixp.backend.model.domain.TaskAttempt;
import mk.com.finkixp.backend.model.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Set;

public interface TaskAttemptRepository extends JpaRepository<TaskAttempt, Long> {

    boolean existsByUserAndTask(User user, Task task);

    @Query("select ta.task.id from TaskAttempt ta where ta.user.username = :username")
    Set<Long> findAttemptedTaskIdsByUsername(@Param("username") String username);
}
