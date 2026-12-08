package ma.fstt.profiles.service.impl;

import ma.fstt.profiles.dto.ProfileUpdateRequest;
import ma.fstt.profiles.entity.AppUser;
import ma.fstt.profiles.entity.Profile;
import ma.fstt.profiles.repository.ProfileRepository;
import ma.fstt.profiles.repository.UserRepository;
import ma.fstt.profiles.service.ProfileService;
import ma.fstt.profiles.exception.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProfileServiceImpl implements ProfileService {

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Profile> findAll() {
        return profileRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Profile findByUsername(String username) {
        return load(username).getProfile();
    }

    @Override
    public Profile updateByUsername(String username, ProfileUpdateRequest r) {
        AppUser user = load(username);
        Profile p = user.getProfile() != null ? user.getProfile() : new Profile();
        p.setFirstName(r.firstName());
        p.setLastName(r.lastName());
        p.setPhone(r.phone());
        p.setAddress(r.address());
        p.setBio(r.bio());
        user.setProfile(p);
        return userRepository.save(user).getProfile();
    }

    private AppUser load(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }
}
