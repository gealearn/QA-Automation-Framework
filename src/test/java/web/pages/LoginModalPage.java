package web.pages;

import org.openqa.selenium.By;

/**
 * Modal "Log in" pada Demoblaze.
 */
public class LoginModalPage extends BasePage {

    private static final By MODAL = By.id("logInModal");
    private static final By USERNAME_INPUT = By.id("loginusername");
    private static final By PASSWORD_INPUT = By.id("loginpassword");
    // Tombol submit tidak punya id, jadi di-scope ke dalam modalnya supaya
    // tidak bentrok dengan tombol primary milik modal lain (sign up / order).
    private static final By SUBMIT_BUTTON = By.cssSelector("#logInModal button.btn-primary");

    public void waitUntilReady() {
        waitModalReady(MODAL);
    }

    public void login(String username, String password) {
        waitUntilReady();
        type(USERNAME_INPUT, username);
        type(PASSWORD_INPUT, password);
        click(SUBMIT_BUTTON);
    }

    public void submitEmptyForm() {
        waitUntilReady();
        type(USERNAME_INPUT, "");
        type(PASSWORD_INPUT, "");
        click(SUBMIT_BUTTON);
    }

    public String readAlertMessage() {
        return readAndAcceptAlert();
    }

    public void waitUntilClosed() {
        waitModalClosed(MODAL);
    }
}
