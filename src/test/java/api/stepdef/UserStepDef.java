package api.stepdef;

import api.client.UserApiClient;
import api.context.ApiContext;
import api.model.UserRequest;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Step definition untuk resource {@code /user} DummyAPI.
 * Hanya berisi "aksi"; seluruh assertion ada di {@link ResponseValidationStepDef}.
 */
public class UserStepDef {

    private final ApiContext context;
    private final UserApiClient userApi = new UserApiClient();

    public UserStepDef(ApiContext context) {
        this.context = context;
    }

    @Given("the DummyAPI user service is available")
    public void theDummyApiUserServiceIsAvailable() {
        Response response = userApi.getUsers(10);
        if (response.getStatusCode() != 200) {
            throw new IllegalStateException(
                    "DummyAPI tidak siap digunakan. Status: " + response.getStatusCode()
                            + ", body: " + response.asString());
        }
    }

    @When("the user requests the user list with limit {int}")
    public void theUserRequestsTheUserListWithLimit(int limit) {
        context.setResponse(userApi.getUsers(limit));
    }

    @When("the user requests the user list without an app-id")
    public void theUserRequestsTheUserListWithoutAnAppId() {
        context.setResponse(userApi.getUsersWithoutAppId());
    }

    @When("the user requests the user list with an unregistered app-id")
    public void theUserRequestsTheUserListWithAnUnregisteredAppId() {
        context.setResponse(userApi.getUsersWithAppId("ffffffffffffffffffffffff"));
    }

    @When("the user creates a new user with first name {string} and last name {string}")
    public void theUserCreatesANewUserWith(String firstName, String lastName) {
        UserRequest payload = UserRequest.create(firstName, lastName);
        Response response = userApi.createUser(payload);
        context.setResponse(response);

        // Simpan id-nya supaya bisa dipakai step berikutnya dan dibersihkan di hook
        if (response.getStatusCode() == 200) {
            context.registerCreatedUser(response.jsonPath().getString("id"), payload.getEmail());
        }
    }

    @When("the user creates a new user with first name {string}, last name {string} and email {string}")
    public void theUserCreatesANewUserWithEmail(String firstName, String lastName, String email) {
        UserRequest payload = new UserRequest(firstName, lastName, email);
        Response response = userApi.createUser(payload);
        context.setResponse(response);

        if (response.getStatusCode() == 200) {
            context.registerCreatedUser(response.jsonPath().getString("id"), payload.getEmail());
        }
    }

    @When("the user retrieves the newly created user by id")
    public void theUserRetrievesTheNewlyCreatedUserById() {
        context.setResponse(userApi.getUserById(context.getCreatedUserId()));
    }

    @When("the user retrieves a user with id {string}")
    public void theUserRetrievesAUserWithId(String id) {
        context.setResponse(userApi.getUserById(id));
    }

    @When("the user updates the newly created user first name to {string}")
    public void theUserUpdatesTheNewlyCreatedUserFirstNameTo(String newFirstName) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("firstName", newFirstName);
        context.setResponse(userApi.updateUser(context.getCreatedUserId(), payload));
    }

    @When("the user deletes the newly created user")
    public void theUserDeletesTheNewlyCreatedUser() {
        String id = context.getCreatedUserId();
        context.setResponse(userApi.deleteUser(id));

        // Sudah dihapus di skenario -> jangan dihapus lagi oleh hook cleanup
        if (context.getResponse().getStatusCode() == 200) {
            context.forgetCreatedUser(id);
        }
    }
}
