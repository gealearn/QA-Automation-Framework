package api.client;

import api.model.UserRequest;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Client untuk resource {@code /user} pada DummyAPI.
 *
 * <p>Kelas ini hanya bertugas mengirim request dan mengembalikan
 * {@link Response} mentah. Seluruh assertion dilakukan di step definition,
 * sehingga client tetap reusable untuk skenario positif maupun negatif.
 */
public class UserApiClient {

    private static final String USER_PATH = "/user";
    private static final String USER_BY_ID_PATH = "/user/{id}";
    private static final String CREATE_USER_PATH = "/user/create";

    public Response getUsers(int limit) {
        return given()
                .spec(ApiSpecFactory.authorized())
                .queryParam("limit", limit)
                .when()
                .get(USER_PATH);
    }

    public Response getUsersWithoutAppId() {
        return given()
                .spec(ApiSpecFactory.withoutAppId())
                .when()
                .get(USER_PATH);
    }

    public Response getUsersWithAppId(String appId) {
        return given()
                .spec(ApiSpecFactory.withAppId(appId))
                .when()
                .get(USER_PATH);
    }

    public Response getUserById(String id) {
        return given()
                .spec(ApiSpecFactory.authorized())
                .pathParam("id", id)
                .when()
                .get(USER_BY_ID_PATH);
    }

    public Response createUser(UserRequest payload) {
        return given()
                .spec(ApiSpecFactory.authorized())
                .contentType("application/json")
                .body(payload)
                .when()
                .post(CREATE_USER_PATH);
    }

    public Response updateUser(String id, Map<String, Object> payload) {
        return given()
                .spec(ApiSpecFactory.authorized())
                .contentType("application/json")
                .pathParam("id", id)
                .body(payload)
                .when()
                .put(USER_BY_ID_PATH);
    }

    public Response deleteUser(String id) {
        return given()
                .spec(ApiSpecFactory.authorized())
                .pathParam("id", id)
                .when()
                .delete(USER_BY_ID_PATH);
    }
}
