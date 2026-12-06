package com.qaschool.api.tests;

import com.qaschool.api.models.RegisterRequest;
import com.qaschool.api.models.RegisterResponse;
import com.qaschool.api.models.LoginRequest;
import com.qaschool.api.models.UpdateProfileRequest;
import com.qaschool.api.utils.ApiConfig;

import io.restassured.response.Response;

import org.testng.annotations.Test;
import org.testng.annotations.AfterMethod;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertEquals;

public class UserLifecycleTest {

    private String loginToken;
    private String registerToken;
    private boolean accountClosed = false;

    @Test
    public void testUserLifecycle() {

        // REGISTER

        String email = "mihnea_" + System.currentTimeMillis() + "@hapifyme.com";

        RegisterRequest user = new RegisterRequest(
                "Mihnea",
                "Tester",
                email,
                "Password123!"
        );

        Response response = given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType("application/json")
                .body(user)
                .when()
                .post("/auth/register")
                .then()
                .statusCode(201)
                .extract().response();

        // REGISTER RESPONSE DESERIALIZATION

        RegisterResponse registerResponse = response.as(RegisterResponse.class);

        assertEquals(registerResponse.isSuccess(), true,
                "Registration was not successful");

        assertEquals(registerResponse.getStatus(), 201,
                "Incorrect registration status");

        registerToken = registerResponse.getData().getToken();

        String username = registerResponse.getData().getUser().getUsername();

        assertNotNull(registerToken, "Token should not be null");
        assertFalse(registerToken.isEmpty(), "Token should not be empty");

        assertNotNull(username, "Username should not be null");
        assertFalse(username.isEmpty(), "Username should not be empty");


        // LOGIN

        LoginRequest loginRequest = new LoginRequest(
                email,
                "Password123!"
        );

        Response loginResponse = given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType("application/json")
                .body(loginRequest)
                .when()
                .post("/auth/login")
                .then()
                .statusCode(200)
                .extract().response();

        // LOGIN RESPONSE DESERIALIZATION

        RegisterResponse loginData = loginResponse.as(RegisterResponse.class);

        assertEquals(loginData.isSuccess(), true,
                "Login was not successful");

        assertEquals(loginData.getStatus(), 200,
                "Incorrect login status");

        loginToken = loginData.getData().getToken();

        assertNotNull(loginToken, "Login token should not be null");
        assertFalse(loginToken.isEmpty(), "Login token should not be empty");

        String loginUsername = loginData.getData().getUser().getUsername();

        assertNotNull(loginUsername, "Login username should not be null");

        assertEquals(loginUsername, username,
                "Login username does not match registered username");


        // READ PROFILE

        Response profileResponse = given()
                .baseUri(ApiConfig.BASE_URI)
                .auth().oauth2(loginToken)
                .when()
                .get("/auth/me")
                .then()
                .statusCode(200)
                .extract().response();

        String profileEmail = profileResponse.jsonPath().getString("data.user.email");
        String profileFirstName = profileResponse.jsonPath().getString("data.user.first_name");
        String profileLastName = profileResponse.jsonPath().getString("data.user.last_name");
        String profileUsername = profileResponse.jsonPath().getString("data.user.username");

        assertEquals(profileEmail, email, "Email does not match");
        assertEquals(profileFirstName, "Mihnea", "First name does not match");
        assertEquals(profileLastName, "Tester", "Last name does not match");
        assertEquals(profileUsername, username, "Username does not match");


        // UPDATE PROFILE

        UpdateProfileRequest updateRequest = new UpdateProfileRequest(
                "MihneaUpdated"
        );

        Response updateResponse = given()
                .baseUri(ApiConfig.BASE_URI)
                .auth().oauth2(loginToken)
                .contentType("application/json")
                .body(updateRequest)
                .when()
                .put("/users/profile")
                .then()
                .statusCode(200)
                .extract().response();

        String updatedFirstName = updateResponse.jsonPath()
                .getString("data.user.first_name");

        assertEquals(updatedFirstName, "MihneaUpdated",
                "First name was not updated");


        // VERIFY UPDATED PROFILE

        Response updatedProfileResponse = given()
                .baseUri(ApiConfig.BASE_URI)
                .auth().oauth2(loginToken)
                .when()
                .get("/auth/me")
                .then()
                .statusCode(200)
                .extract().response();

        String savedFirstName = updatedProfileResponse.jsonPath()
                .getString("data.user.first_name");

        assertEquals(savedFirstName, "MihneaUpdated",
                "Updated first name was not saved");


        // CLOSE ACCOUNT

        Response deleteResponse = given()
                .baseUri(ApiConfig.BASE_URI)
                .auth().oauth2(loginToken)
                .when()
                .post("/users/close-account")
                .then()
                .statusCode(200)
                .extract().response();

        String accountStatus = deleteResponse.jsonPath()
                .getString("data.status");

        if ("closed".equals(accountStatus)) {
            accountClosed = true;
        }

        assertEquals(accountStatus, "closed", "Account was not closed");


        // NEGATIVE CHECK - GET PROFILE AFTER CLOSURE

        Response closedProfileResponse = given()
                .baseUri(ApiConfig.BASE_URI)
                .auth().oauth2(loginToken)
                .when()
                .get("/auth/me")
                .then()
                .statusCode(403)
                .extract().response();

        String errorMessage = closedProfileResponse.jsonPath()
                .getString("message");

        assertEquals(errorMessage,
                "Unauthorized: This account has been closed",
                "Incorrect error message after account closure");


        // NEGATIVE CHECK - LOGIN AFTER CLOSURE

        Response failedLoginResponse = given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType("application/json")
                .body(loginRequest)
                .when()
                .post("/auth/login")
                .then()
                .statusCode(401)
                .extract().response();

        String loginErrorMessage = failedLoginResponse.jsonPath()
                .getString("message");

        assertEquals(loginErrorMessage,
                "Invalid credentials or account closed",
                "Incorrect error message after failed login");
    }


    // AUTOMATIC CLEANUP

    @AfterMethod(alwaysRun = true)
    public void tearDown() {

        if (!accountClosed) {

            String tokenToUse = loginToken != null
                    ? loginToken
                    : registerToken;

            if (tokenToUse != null) {

                given()
                        .baseUri(ApiConfig.BASE_URI)
                        .auth().oauth2(tokenToUse)
                        .when()
                        .post("/users/close-account")
                        .then()
                        .statusCode(200);

                accountClosed = true;
            }
        }
    }
}