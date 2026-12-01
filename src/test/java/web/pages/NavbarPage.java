package web.pages;

import org.openqa.selenium.By;

/**
 * Komponen navbar yang muncul di semua halaman Demoblaze.
 *
 * <p>Strategi locator: seluruh elemen navbar punya id unik, jadi
 * {@code By.id} dipakai karena paling cepat dan paling tahan terhadap
 * perubahan layout/CSS.
 */
public class NavbarPage extends BasePage {

    private static final By HOME_LINK = By.cssSelector("a.navbar-brand");
    private static final By LOGIN_LINK = By.id("login2");
    private static final By SIGN_UP_LINK = By.id("signin2");
    private static final By LOGOUT_LINK = By.id("logout2");
    private static final By CART_LINK = By.id("cartur");
    private static final By LOGGED_IN_USER = By.id("nameofuser");

    public void openLoginModal() {
        click(LOGIN_LINK);
    }

    public void openSignUpModal() {
        click(SIGN_UP_LINK);
    }

    public void openCart() {
        click(CART_LINK);
    }

    public void goToHome() {
        click(HOME_LINK);
    }

    public void logout() {
        click(LOGOUT_LINK);
    }

    /** Contoh nilai: {@code "Welcome qa_dodo_fw_2026"}. */
    public String loggedInUserText() {
        return textOf(LOGGED_IN_USER);
    }

    public boolean isUserLoggedIn() {
        return isDisplayed(LOGGED_IN_USER) && isDisplayed(LOGOUT_LINK);
    }

    public boolean isLoginLinkVisible() {
        return isDisplayed(LOGIN_LINK);
    }
}
