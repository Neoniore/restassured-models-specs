package tests;

import models.login.LoginRequestModel;
import models.login.LogoutRequestModel;
import models.login.SuccessfulLoginResponseModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

public class LoginTests extends TestBase {
    String username;
    String password;

    @Test
    @DisplayName("Успешная авторизация с корректными кредами")
    public void SuccessfulLogin() {
        username = "user_148a19a4-8311-416b-8321-1576be4af842";
        password = "pasword1234";

        LoginRequestModel loginRequestData = new LoginRequestModel(username, password);
        SuccessfulLoginResponseModel successfulLoginResponse = given()
                .log().headers()
                .contentType(JSON)
                .body(loginRequestData)

                .when()
                .post("/api/v1/auth/token/")

                .then()
                .log().all()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/successful_login_response_schema.json"))
                .extract()
                .as(SuccessfulLoginResponseModel.class);

        String expectedTokenPrefix = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlIjoi";
        String actualAccess = successfulLoginResponse.access();
        String actualRefresh = successfulLoginResponse.refresh();

        assertThat(actualAccess).startsWith(expectedTokenPrefix);
        assertThat(actualRefresh).startsWith(expectedTokenPrefix);
        assertThat(actualAccess).isNotEqualTo(actualRefresh);
    }

    @Test
    @DisplayName("Успешный логаут")
    public void SuccessfulLogout() {
        username = "user_148a19a4-8311-416b-8321-1576be4af842";
        password = "pasword1234";

        LoginRequestModel loginRequestData = new LoginRequestModel(username, password);
        SuccessfulLoginResponseModel successfulLoginResponse = given()
                .log().headers()
                .contentType(JSON)
                .body(loginRequestData)

                .when()
                .post("/api/v1/auth/token/")

                .then()
                .log().all()
                .statusCode(200)
                .extract()
                .as(SuccessfulLoginResponseModel.class);

        String actualAccess = successfulLoginResponse.access();
        String actualRefresh = successfulLoginResponse.refresh();

        LogoutRequestModel logoutRequestData = new LogoutRequestModel(actualRefresh);
        Map successfulLogoutResponse = given()
                .log().headers()
                .contentType(JSON)
                .body(logoutRequestData)

                .when()
                .post("/api/v1/auth/logout/")

                .then()
                .log().all()
                .statusCode(200)
                .extract()
                .as(Map.class);

        assertThat(successfulLogoutResponse).isEmpty();
    }
}
