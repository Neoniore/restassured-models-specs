package tests;

import models.RegistrationRequestModel;
import models.SuccessfulRegistrationResponseModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
                .extract()
                .as(SuccessfulRegistrationResponseModel.class);

        assertEquals(username, registrationResponse.username());
    }

}
