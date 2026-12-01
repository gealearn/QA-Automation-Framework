package web.pages;

import org.openqa.selenium.By;

/**
 * Halaman detail produk Demoblaze (prod.html).
 */
public class ProductDetailPage extends BasePage {

    private static final By PRODUCT_NAME = By.cssSelector("h2.name");
    private static final By PRODUCT_PRICE = By.cssSelector("h3.price-container");
    private static final By ADD_TO_CART_BUTTON = By.cssSelector("a.btn-success");
    private static final By PRODUCT_DESCRIPTION = By.id("more-information");

    public String productName() {
        return textOf(PRODUCT_NAME);
    }

    /**
     * Mengembalikan harga bersih tanpa embel-embel.
     * Teks aslinya berformat {@code "$360 *includes tax"}.
     */
    public String productPrice() {
        return textOf(PRODUCT_PRICE).split("\\*")[0].trim();
    }

    public boolean isDescriptionVisible() {
        return isDisplayed(PRODUCT_DESCRIPTION);
    }

    public void addToCart() {
        click(ADD_TO_CART_BUTTON);
    }

    public String readAlertMessage() {
        return readAndAcceptAlert();
    }
}
