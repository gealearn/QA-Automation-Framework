package api.hooks;

import api.client.UserApiClient;
import api.context.ApiContext;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Scenario;

import java.nio.charset.StandardCharsets;

/**
 * Hook khusus skenario API.
 *
 * <p>Tanggung jawabnya dua:
 * <ol>
 *     <li>Melampirkan response terakhir ke Cucumber report ketika skenario gagal,
 *         supaya kegagalan bisa dianalisis tanpa menjalankan ulang test.</li>
 *     <li>Membersihkan user yang dibuat selama skenario (test data cleanup),
 *         agar test idempotent dan tidak menumpuk data di server publik.</li>
 * </ol>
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
