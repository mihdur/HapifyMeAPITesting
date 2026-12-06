package com.qaschool.api.tests;

import com.qaschool.api.models.RegisterRequest;
import com.qaschool.api.utils.ApiConfig;
import com.qaschool.api.utils.ApiPollerV1;
import io.restassured.response.Response;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.equalTo;
import static io.restassured.RestAssured.given;
import static org.testng.Assert.assertEquals;

import static org.testng.Assert.fail;

public class UserAsyncTest {

    private String tokenAna;
    private String tokenBogdan;

    private String usernameAna;
    private String usernameBogdan;

    @BeforeClass
    public void setUp() {

        String emailAna = "ana_" + System.currentTimeMillis() + "@hapifyme.com";

        RegisterRequest ana = new RegisterRequest(
                "Ana",
                "Tester",
                emailAna,
                "Password123!"
        );

        Response responseAna = given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType("application/json")
                .body(ana)
                .when()
                .post("/auth/register")
                .then()
                .statusCode(201)
                .extract().response();

        tokenAna = responseAna.jsonPath().getString("data.token");
        usernameAna = responseAna.jsonPath().getString("data.user.username");

        String emailBogdan = "bogdan_" + System.currentTimeMillis() + "@hapifyme.com";

        RegisterRequest bogdan = new RegisterRequest(
                "Bogdan",
                "Tester",
                emailBogdan,
                "Password123!"
        );

        Response responseBogdan = given()
                .baseUri("https://apps.qualiadept.eu/hapifyme/api/v1")
                .contentType("application/json")
                .body(bogdan)
                .when()
                .post("/auth/register")
                .then()
                .statusCode(201)
                .extract().response();

        tokenBogdan = responseBogdan.jsonPath().getString("data.token");
        usernameBogdan = responseBogdan.jsonPath().getString("data.user.username");
    }

    @Test
    public void testFriendRequestAsync() {

        given()
                .baseUri("https://apps.qualiadept.eu/hapifyme/api/v1")
                .auth().oauth2(tokenAna)
                .pathParam("username", usernameBogdan)
                .when()
                .post("/friends/request/{username}")
                .then()
                .statusCode(200);

        int pendingRequests = ApiPollerV1.asteaptaValoare(
                "Bogdan receives a friend request",
                tokenBogdan,
                "/auth/me",
                "data.user.counts.pending_requests",
                equalTo(1)
        );

        assertEquals(pendingRequests, 1, "Incorrect pending requests count");
    }

    @Test
    public void testUnreadMessagesAsync() {

        given()
                .baseUri("https://apps.qualiadept.eu/hapifyme/api/v1")
                .auth().oauth2(tokenAna)
                .contentType("application/json")
                .pathParam("username", usernameBogdan)
                .body(java.util.Map.of("body", "Hello Bogdan!"))
                .when()
                .post("/messages/{username}")
                .then()
                .statusCode(201);

        int unreadMessages = ApiPollerV1.asteaptaValoare(
                "Bogdan receives an unread message",
                tokenBogdan,
                "/auth/me",
                "data.user.counts.unread_messages",
                equalTo(1)
        );

        assertEquals(unreadMessages, 1, "Incorrect unread messages count");
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {

        StringBuilder errors = new StringBuilder();

        try {
            closeAccount(tokenAna);
        } catch (Exception | AssertionError e) {
            errors.append("Failed to close Ana's account: ")
                    .append(e.getMessage())
                    .append("\n");
        }

        try {
            closeAccount(tokenBogdan);
        } catch (Exception | AssertionError e) {
            errors.append("Failed to close Bogdan's account: ")
                    .append(e.getMessage())
                    .append("\n");
        }

        if (errors.length() > 0) {
            fail(errors.toString());
        }
    }

    private void closeAccount(String token) {

        if (token != null) {
            given()
                    .baseUri(ApiConfig.BASE_URI)
                    .auth().oauth2(token)
                    .when()
                    .post("/users/close-account")
                    .then()
                    .statusCode(200);
        }
    }
}