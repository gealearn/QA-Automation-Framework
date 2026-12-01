package api.context;

import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.List;

/**
 * State yang dibagi antar step definition API dalam satu skenario.
 * Di-inject PicoContainer, jadi tiap skenario dapat object baru.
 */
public class ApiContext {

    private Response response;
    private String createdUserId;
    private String createdUserEmail;

    /** Semua user yang dibuat selama skenario, untuk dibersihkan di hook. */
    private final List<String> createdUserIds = new ArrayList<>();

    public Response getResponse() {
        if (response == null) {
            throw new IllegalStateException("Belum ada response. Pastikan step request dijalankan lebih dulu.");
        }
        return response;
    }

    public void setResponse(Response response) {
        this.response = response;
    }

    public String getCreatedUserId() {
        if (createdUserId == null) {
            throw new IllegalStateException("Belum ada user yang dibuat pada skenario ini.");
        }
        return createdUserId;
    }

    public void registerCreatedUser(String id, String email) {
        this.createdUserId = id;
        this.createdUserEmail = email;
        if (id != null) {
            this.createdUserIds.add(id);
        }
    }

    public void forgetCreatedUser(String id) {
        this.createdUserIds.remove(id);
    }

    public String getCreatedUserEmail() {
        return createdUserEmail;
    }

    public List<String> getCreatedUserIds() {
        return new ArrayList<>(createdUserIds);
    }
}
