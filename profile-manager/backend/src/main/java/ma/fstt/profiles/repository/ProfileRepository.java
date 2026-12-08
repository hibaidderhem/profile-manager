package ma.fstt.profiles.repository;

import ma.fstt.profiles.entity.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
}
