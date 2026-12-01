package web.stepdef;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.junit.jupiter.api.Assertions;
import web.context.WebContext;
import web.pages.PageObjectManager;

/**
 * Step yang dipakai lintas feature Web UI (navigasi awal dan assertion alert).
 */
public class CommonWebStepDef {

    private final PageObjectManager pages;
    private final WebContext context;

    public CommonWebStepDef(PageObjectManager pages, WebContext context) {
        this.pages = pages;
        this.context = context;
    }

    @Given("the user is on the Demoblaze home page")
    public void theUserIsOnTheDemoblazeHomePage() {
        pages.homePage().open();
    }

    @Then("an alert should be shown with message {string}")
    public void anAlertShouldBeShownWithMessage(String expected) {
        Assertions.assertEquals(expected, context.getLastAlertMessage(),
                "Pesan alert tidak sesuai");
    }
}
