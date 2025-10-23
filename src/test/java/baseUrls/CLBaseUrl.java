package baseUrls;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public class CLBaseUrl {

    public static RequestSpecification spec;
    private static String baseUrl = "https://thinking-tester-contact-list.herokuapp.com";

    static {
        spec = new RequestSpecBuilder()
                .setBaseUri(baseUrl)
                .setContentType(ContentType.JSON)
                .addHeader("Authorization", "Bearer " + getToken())
                .build();
    }

    private static String getToken() {
        String cre = """
                {
                    "email": "claruswaysda@gmail.com",
                    "password": "Sda.123"
                }""";
        return given()
                .body(cre)
                .contentType(ContentType.JSON)
                .post(baseUrl + "/users/login")
                .jsonPath()
                .getString("token");
    }
}