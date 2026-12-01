package web.pages;

import org.openqa.selenium.By;

/**
 * Modal "Sign up" pada Demoblaze.
 */
public class SignUpModalPage extends BasePage {

    private static final By MODAL = By.id("signInModal");
    private static final By USERNAME_INPUT = By.id("sign-username");
    private static final By PASSWORD_INPUT = By.id("sign-password");
    private static final By SUBMIT_BUTTON = By.cssSelector("#signInModal button.btn-primary");

    public void signUp(String username, String password) {
        waitModalReady(MODAL);
        type(USERNAME_INPUT, username);
        type(PASSWORD_INPUT, password);
        click(SUBMIT_BUTTON);
    }

    public String readAlertMessage() {
        return readAndAcceptAlert();
    }
}
