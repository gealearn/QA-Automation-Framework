package web.pages;

import common.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Halaman katalog produk Demoblaze (index.html).
 *
 * <p>Daftar produk dimuat lewat AJAX ke dalam {@code #tbodyid}, sehingga
 * setiap pembacaan daftar produk selalu didahului explicit wait.
 */
public class HomePage extends BasePage {

    private static final By PRODUCT_CONTAINER = By.id("tbodyid");
    private static final By PRODUCT_CARD = By.cssSelector("#tbodyid .card");
    private static final By PRODUCT_TITLE = By.cssSelector("#tbodyid .card .card-title a");
    private static final By CATEGORY_CONTAINER = By.id("itemc");

    public void open() {
        navigateTo(ConfigReader.get("web.base.url"));
        waitProductsLoaded();
    }

    /**
     * Memilih kategori pada sidebar.
     * Memakai {@code By.linkText} karena kategori hanya dibedakan oleh teksnya
     * (elemennya tidak punya id maupun class yang unik).
     */
    public void selectCategory(String categoryName) {
        List<String> before = currentTitles();
        click(By.linkText(categoryName));
        // Daftar produk di-render ulang lewat AJAX. Menunggu "isi daftar berubah"
        // jauh lebih andal daripada Thread.sleep, karena jumlah produk tiap
        // kategori berbeda-beda. Sengaja memakai findElements langsung (bukan
        // productNames()) agar tidak terjadi explicit wait bersarang.
        wait.until(d -> {
            List<String> after = currentTitles();
            return !after.isEmpty() && !after.equals(before);
        });
    }

    private List<String> currentTitles() {
        return driver.findElements(PRODUCT_TITLE).stream()
                .map(e -> e.getText().trim())
                .collect(Collectors.toList());
    }

    public void openProductDetail(String productName) {
        click(By.linkText(productName));
    }

    public List<String> productNames() {
        return textsOf(PRODUCT_TITLE);
    }

    public int productCount() {
        return driver.findElements(PRODUCT_CARD).size();
    }

    public boolean isCategoryListVisible() {
        return isDisplayed(CATEGORY_CONTAINER);
    }

    private void waitProductsLoaded() {
        waitVisible(PRODUCT_CONTAINER);
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(PRODUCT_CARD, 0));
    }
}
