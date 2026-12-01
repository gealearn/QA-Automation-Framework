package web.pages;

import org.openqa.selenium.By;

import java.util.Map;

/**
 * Modal "Place order" beserta dialog konfirmasi pembelian (sweet-alert).
 */
public class OrderModalPage extends BasePage {

    private static final By MODAL = By.id("orderModal");
    private static final By NAME_INPUT = By.id("name");
    private static final By COUNTRY_INPUT = By.id("country");
    private static final By CITY_INPUT = By.id("city");
    private static final By CARD_INPUT = By.id("card");
    private static final By MONTH_INPUT = By.id("month");
    private static final By YEAR_INPUT = By.id("year");
    private static final By PURCHASE_BUTTON = By.cssSelector("#orderModal button.btn-primary");

    private static final By CONFIRMATION_DIALOG = By.cssSelector(".sweet-alert");
    private static final By CONFIRMATION_TITLE = By.cssSelector(".sweet-alert h2");
    private static final By CONFIRMATION_DETAIL = By.cssSelector(".sweet-alert p.lead");

    public void waitUntilReady() {
        waitModalReady(MODAL);
    }

    /**
     * Mengisi form order dari data table Gherkin.
     * Field yang tidak ada di map sengaja dibiarkan kosong supaya
     * skenario validasi form bisa memakai method yang sama.
     */
    public void fillOrderForm(Map<String, String> data) {
        waitUntilReady();
        typeIfPresent(NAME_INPUT, data.get("name"));
        typeIfPresent(COUNTRY_INPUT, data.get("country"));
        typeIfPresent(CITY_INPUT, data.get("city"));
        typeIfPresent(CARD_INPUT, data.get("creditCard"));
        typeIfPresent(MONTH_INPUT, data.get("month"));
        typeIfPresent(YEAR_INPUT, data.get("year"));
    }

    public void purchase() {
        click(PURCHASE_BUTTON);
    }

    public String readAlertMessage() {
        return readAndAcceptAlert();
    }

    public boolean isConfirmationVisible() {
        return isDisplayed(CONFIRMATION_DIALOG);
    }

    public String confirmationTitle() {
        return textOf(CONFIRMATION_TITLE);
    }

    /** Berisi Id, Amount, Card Number, Name dan Date dalam satu blok teks. */
    public String confirmationDetail() {
        return textOf(CONFIRMATION_DETAIL);
    }

    private void typeIfPresent(By locator, String value) {
        if (value != null && !value.isEmpty()) {
            type(locator, value);
        }
    }
}
