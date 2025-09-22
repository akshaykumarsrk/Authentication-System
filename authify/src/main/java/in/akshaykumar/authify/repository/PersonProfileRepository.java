package in.akshaykumar.authify.repository;

import in.akshaykumar.authify.model.PersonProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PersonProfileRepository extends JpaRepository<PersonProfile,Long> {

    Optional<PersonProfile> findByEmail(String email);

    Boolean existsByEmail(String email);
}
