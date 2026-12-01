package api.client;

import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * Client untuk resource {@code /tag} pada DummyAPI.
 */
public class TagApiClient {

    private static final String TAG_PATH = "/tag";

    public Response getTags() {
        return given()
                .spec(ApiSpecFactory.authorized())
                .when()
                .get(TAG_PATH);
    }

    public Response getTagsWithoutAppId() {
        return given()
                .spec(ApiSpecFactory.withoutAppId())
                .when()
                .get(TAG_PATH);
    }
}
