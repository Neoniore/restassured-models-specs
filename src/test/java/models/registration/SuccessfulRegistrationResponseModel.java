package models.registration;

public record SuccessfulRegistrationResponseModel(
    String id,
    String username,
    String lastName,
    String email,
    String remoteAddr
)
{}
