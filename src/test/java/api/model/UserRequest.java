package api.model;

/**
 * Payload untuk endpoint create / update user DummyAPI.
 *
 * <p>Field yang bernilai {@code null} tidak akan diserialisasi oleh
 * Rest Assured (Jackson), sehingga POJO yang sama bisa dipakai untuk
 * create (lengkap) maupun update (parsial).
 */
public class UserRequest {

    private String firstName;
    private String lastName;
    private String email;

    public UserRequest() {
        // dibutuhkan Jackson
    }

    public UserRequest(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    /** Payload create dengan email unik supaya test idempotent. */
    public static UserRequest create(String firstName, String lastName) {
        String uniqueEmail = String.format("qa.auto.%d@example.com", System.nanoTime());
        return new UserRequest(firstName, lastName, uniqueEmail);
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
