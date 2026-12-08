package ma.fstt.profiles.dto;
public record LoginResponse(String token, String type, long expiresInMs, UserDto user) {}
