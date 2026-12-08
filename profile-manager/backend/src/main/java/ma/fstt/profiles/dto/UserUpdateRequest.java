package ma.fstt.profiles.dto;

/** Also used as the GraphQL input type "UserUpdateInput". Null fields are left unchanged. */
public record UserUpdateRequest(String email, String password, String firstName, String lastName, String phone) {}
