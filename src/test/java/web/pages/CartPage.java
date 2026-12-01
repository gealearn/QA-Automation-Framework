package web.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Halaman keranjang belanja Demoblaze (cart.html).
 */
public class CartPage extends BasePage {

    private static final By CART_ROW = By.cssSelector("#tbodyid tr.success");
    private static final By ROW_TITLE = By.cssSelector("td:nth-child(2)");
    private static final By ROW_PRICE = By.cssSelector("td:nth-child(3)");
    private static final By ROW_DELETE = By.cssSelector("td:nth-child(4) a");
    private static final By TOTAL_PRICE = By.id("totalp");
    private static final By PLACE_ORDER_BUTTON = By.cssSelector("button[data-target='#orderModal']");

    /** Menunggu minimal satu baris keranjang ter-render oleh AJAX. */
    public void waitUntilLoaded() {
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(CART_ROW, 0));
    }

    public List<String> productNames() {
        return driver.findElements(CART_ROW).stream()
                .map(row -> row.findElement(ROW_TITLE).getText().trim())
                .collect(Collectors.toList());
    }

    public int itemCount() {
        return driver.findElements(CART_ROW).size();
    }

    public String priceOf(String productName) {
        for (WebElement row : driver.findElements(CART_ROW)) {
            if (row.findElement(ROW_TITLE).getText().trim().equals(productName)) {
                return row.findElement(ROW_PRICE).getText().trim();
            }
        }
        throw new AssertionError("Produk '" + productName + "' tidak ada di keranjang. "
                + "Isi keranjang saat ini: " + productNames());
    }

    public void removeProduct(String productName) {
        int before = itemCount();
        for (WebElement row : driver.findElements(CART_ROW)) {
            if (row.findElement(ROW_TITLE).getText().trim().equals(productName)) {
                row.findElement(ROW_DELETE).click();
                // Penghapusan diproses lewat AJAX, tunggu sampai jumlah baris berkurang
                wait.until(ExpectedConditions.numberOfElementsToBe(CART_ROW, before - 1));
                return;
            }
        }
        throw new AssertionError("Produk '" + productName + "' tidak ada di keranjang");
    }

    public String totalPrice() {
        return textOf(TOTAL_PRICE);
    }

    public void placeOrder() {
        click(PLACE_ORDER_BUTTON);
    }
}
