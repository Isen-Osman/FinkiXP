package mk.com.finkixp.backend.repository;

import mk.com.finkixp.backend.model.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {

    Optional<User> findByUsername(String username);

    Optional<User> findByUsernameAndPassword(String username, String password);

    org.springframework.security.core.userdetails.User findByName(String name);

    List<User> findTop10ByOrderByLevelDescXpPointsDesc();

}
