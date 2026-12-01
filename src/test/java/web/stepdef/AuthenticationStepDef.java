package web.stepdef;

import common.config.ConfigReader;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;
import web.context.WebContext;
import web.pages.PageObjectManager;

/**
 * Step definition untuk fitur autentikasi Demoblaze (login, logout, sign up).
 */
public class AuthenticationStepDef {

    private final PageObjectManager pages;
    private final WebContext context;

    public AuthenticationStepDef(PageObjectManager pages, WebContext context) {
        this.pages = pages;
        this.context = context;
    }

    @When("the user logs in with valid credentials")
    public void theUserLogsInWithValidCredentials() {
        pages.navbar().openLoginModal();
        pages.loginModal().login(
                ConfigReader.get("web.user.username"),
                ConfigReader.get("web.user.password"));
        pages.loginModal().waitUntilClosed();
    }

    @When("the user tries to log in with username {string} and password {string}")
    public void theUserTriesToLogInWith(String username, String password) {
        pages.navbar().openLoginModal();
        pages.loginModal().login(username, password);
        context.setLastAlertMessage(pages.loginModal().readAlertMessage());
    }

    @When("the user tries to sign up with the already registered username")
    public void theUserTriesToSignUpWithTheAlreadyRegisteredUsername() {
        pages.navbar().openSignUpModal();
        pages.signUpModal().signUp(
                ConfigReader.get("web.user.username"),
                ConfigReader.get("web.user.password"));
        context.setLastAlertMessage(pages.signUpModal().readAlertMessage());
    }

    @When("the user logs out")
    public void theUserLogsOut() {
        pages.navbar().logout();
    }

    @Then("the user should be logged in as the registered account")
    public void theUserShouldBeLoggedInAsTheRegisteredAccount() {
        String expected = "Welcome " + ConfigReader.get("web.user.username");
        Assertions.assertTrue(pages.navbar().isUserLoggedIn(),
                "Navbar tidak menampilkan status login");
        Assertions.assertEquals(expected, pages.navbar().loggedInUserText(),
                "Teks sambutan di navbar tidak sesuai");
    }

    @Then("the user should not be logged in")
    public void theUserShouldNotBeLoggedIn() {
        Assertions.assertTrue(pages.navbar().isLoginLinkVisible(),
                "Link 'Log in' seharusnya masih tampil karena login gagal");
    }

    @And("the navbar should show the login link again")
    public void theNavbarShouldShowTheLoginLinkAgain() {
        Assertions.assertTrue(pages.navbar().isLoginLinkVisible(),
                "Setelah logout, link 'Log in' seharusnya tampil kembali");
    }
}
