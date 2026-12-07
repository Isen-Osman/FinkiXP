package mk.com.finkixp.backend.repository;

import mk.com.finkixp.backend.model.domain.CompletedTask;
import mk.com.finkixp.backend.model.domain.Task;
import mk.com.finkixp.backend.model.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Set;

public interface CompletedTaskRepository extends JpaRepository<CompletedTask, Long> {

    @Query("select ct.task.id from CompletedTask ct where ct.user.username = :username")
    Set<Long> findCompletedTaskIdsByUsername(@Param("username") String username);

    boolean existsByUserAndTask(User user, Task task);
}
