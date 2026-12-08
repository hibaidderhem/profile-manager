package ma.fstt.profiles.dto;

import java.util.List;

/** Also used as the GraphQL input type "UserInput". */
public record UserCreateRequest(String username, String email, String password,
                                List<String> roles, String firstName, String lastName) {}
