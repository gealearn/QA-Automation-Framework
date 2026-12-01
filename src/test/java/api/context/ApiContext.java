package api.context;

import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.List;

/**
 * Wadah state yang dibagi antar step definition dalam satu skenario.
 *
 * <p>Instance-nya di-inject oleh PicoContainer (cucumber-picocontainer),
 * sehingga setiap skenario otomatis mendapat object baru dan tidak ada
 * kebocoran state antar skenario.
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
