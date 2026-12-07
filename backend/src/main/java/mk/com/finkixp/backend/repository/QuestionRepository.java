package mk.com.finkixp.backend.repository;

import mk.com.finkixp.backend.model.domain.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByTaskIdOrderByOrderIndexAsc(Long taskId);
}
