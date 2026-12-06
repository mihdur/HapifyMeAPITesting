package com.qaschool.api.utils;

import org.hamcrest.Matcher;
import java.time.Duration;

import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;

public class ApiPollerV1 {

    private static final String BASE_URI =
            "https://apps.qualiadept.eu/hapifyme/api/v1";

    public static <T> T asteaptaValoare(
            String alias,
            String token,
            String path,
            String jsonPath,
            Matcher<? super T> matcher) {

        return await()
                .alias(alias)
                .atMost(Duration.ofSeconds(20))
                .pollInterval(Duration.ofSeconds(1))
                .until(() -> given()
                                .baseUri(BASE_URI)
                                .auth().oauth2(token)
                                .accept("application/json")
                                .when()
                                .get(path)
                                .then()
                                .statusCode(200)
                                .extract().<T>path(jsonPath),
                        matcher);
    }
}