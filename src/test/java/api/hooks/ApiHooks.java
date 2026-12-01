package api.hooks;

import api.client.UserApiClient;
import api.context.ApiContext;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Scenario;

import java.nio.charset.StandardCharsets;

/**
 * Hook skenario API: melampirkan response ke report ketika skenario gagal,
 * lalu menghapus user yang dibuat selama skenario supaya test idempotent.
 */
public class ApiHooks {

    private final ApiContext context;
    private final UserApiClient userApi = new UserApiClient();

    public ApiHooks(ApiContext context) {
        this.context = context;
    }

    @AfterStep("@api")
    public void attachResponseOnFailure(Scenario scenario) {
        if (!scenario.isFailed()) {
            return;
        }
        try {
            String body = context.getResponse().asPrettyString();
            scenario.attach(body.getBytes(StandardCharsets.UTF_8), "application/json", "API Response");
        } catch (IllegalStateException e) {
            // Skenario gagal sebelum sempat ada response -> tidak ada yang dilampirkan
            scenario.log("Tidak ada response yang bisa dilampirkan: " + e.getMessage());
        }
    }

    @After("@api")
    public void cleanUpCreatedUsers(Scenario scenario) {
        for (String id : context.getCreatedUserIds()) {
            try {
                int status = userApi.deleteUser(id).getStatusCode();
                scenario.log("Cleanup user " + id + " -> HTTP " + status);
            } catch (Exception e) {
                // Cleanup tidak boleh membuat skenario ikut gagal
                scenario.log("Cleanup user " + id + " gagal: " + e.getMessage());
            }
        }
    }
}
