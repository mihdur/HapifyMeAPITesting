package com.qaschool.api.tests;

import com.qaschool.api.models.LoginRequest;
import com.qaschool.api.utils.ApiConfig;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

public class LoginTest {

    @Test
    public void testLoginWithGitHubSecrets() {

        String email = System.getenv("HAPIFY_USER");
        String password = System.getenv("HAPIFY_PASS");

        if (email == null || email.isBlank() ||
                password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "HAPIFY_USER and HAPIFY_PASS must be configured");
        }

        LoginRequest loginRequest = new LoginRequest(email, password);

        given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType("application/json")
                .body(loginRequest)
                .when()
                .post("/auth/login")
                .then()
                .statusCode(200)
                .body("data.token", notNullValue());
    }
}