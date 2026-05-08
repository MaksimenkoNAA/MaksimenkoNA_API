package com.example.tests;import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class EchoApiTests {

    private static RequestSpecification requestSpec;

    @BeforeClass
    public void setup() {
        requestSpec = new RequestSpecBuilder()
                .setBaseUri("https://postman-echo.com")
                .setContentType("application/json")
                .build();
    }

    // Тест для GET
    @Test
    public void testGetRequest() {
        given()
                .spec(requestSpec)
                .queryParam("test", "value")
                .when()
                .get("/get")
                .then()
                .statusCode(200)
                .body("args.test", equalTo("value"));
    }

    // Тест для POST
    @Test
    public void testPostRequest() {
        String requestBody = "{\"key\": \"value\"}";

        given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/post")
                .then()
                .statusCode(200)
                .body("json.key", equalTo("value"));
    }

    // Тест для PUT
    @Test
    public void testPutRequest() {
        String requestBody = "{\"updated\": \"data\"}";

        given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .put("/put")
                .then()
                .statusCode(200)
                .body("json.updated", equalTo("data"));
    }

    // Тест для PATCH
    @Test
    public void testPatchRequest() {
        String requestBody = "{\"partial\": \"update\"}";

        given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .patch("/patch")
                .then()
                .statusCode(200)
                .body("json.partial", equalTo("update"));
    }

    // Тест для DELETE
    @Test
    public void testDeleteRequest() {
        given()
                .spec(requestSpec)
                .queryParam("item", "toDelete")
                .when()
                .delete("/delete")
                .then()
                .statusCode(200)
                .body("args.item", equalTo("toDelete"));
    }
}