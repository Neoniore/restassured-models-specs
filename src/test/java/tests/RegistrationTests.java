package tests;

import models.registration.RegistrationRequestModel;
import models.registration.SuccessfulRegistrationResponseModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

public class RegistrationTests extends TestBase {
    String username;
    String password;
    String data;

    @BeforeEach
    public void prepareTestData() {
        username = "user_" + UUID.randomUUID().toString();
        password = "pasword1234";
    }

    @Test
    @DisplayName("Успешная регистрация пользователя")
    public void SuccessfulRegistrationTest() {
        RegistrationRequestModel registrationRequestData = new RegistrationRequestModel(username, password);
        SuccessfulRegistrationResponseModel registrationResponse = given()
                .log().headers()
                .contentType(JSON)
                .body(registrationRequestData)

                .when()
                .post("/api/v1/users/register/")

                .then()
                .log().all()
                .statusCode(201)
                .body(matchesJsonSchemaInClasspath("schemas/successful_registration_response_schema.json"))
                .extract()
                .as(SuccessfulRegistrationResponseModel.class);

        assertThat(registrationResponse.username()).isEqualTo(username);
        assertThat(registrationResponse.firstName()).isEmpty();
        assertThat(registrationResponse.lastName()).isEmpty();
        assertThat(registrationResponse.email()).isEmpty();
    }
}
