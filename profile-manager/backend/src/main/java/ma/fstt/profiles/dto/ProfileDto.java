package ma.fstt.profiles.dto;

import ma.fstt.profiles.entity.Profile;

public record ProfileDto(Long id, String username, String firstName, String lastName,
                         String phone, String address, String bio) {
    public static ProfileDto from(Profile p) {
        return new ProfileDto(p.getId(), p.getUser() != null ? p.getUser().getUsername() : null,
                p.getFirstName(), p.getLastName(), p.getPhone(), p.getAddress(), p.getBio());
    }
}
