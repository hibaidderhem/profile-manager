package ma.fstt.profiles.service;

import ma.fstt.profiles.dto.ProfileUpdateRequest;
import ma.fstt.profiles.entity.Profile;
import java.util.List;

public interface ProfileService {
    List<Profile> findAll();
    Profile findByUsername(String username);
    Profile updateByUsername(String username, ProfileUpdateRequest request);
}
