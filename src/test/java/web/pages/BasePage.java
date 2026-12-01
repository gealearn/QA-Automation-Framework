package web.pages;

import common.config.ConfigReader;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import web.driver.DriverFactory;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Induk seluruh Page Object.
 *
 * <p>Menyediakan interaksi dasar yang <b>selalu</b> memakai explicit wait,
 * sehingga tidak ada satu pun page object yang memanggil {@code findElement}
 * secara langsung tanpa menunggu elemen siap. Pola ini yang membuat test
 * stabil di Demoblaze, yang memuat produk lewat AJAX.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage() {
        this.driver = DriverFactory.getDriver();
        this.wait = new WebDriverWait(driver,
                Duration.ofSeconds(ConfigReader.getInt("web.timeout.seconds")));
    }

    /**
     * Membuka URL dengan retry terbatas.
     *
     * <p>Target pengujian adalah situs demo publik yang sesekali gagal diakses
     * karena DNS tidak ter-resolve atau renderer Chrome menggantung. Kegagalan
     * seperti ini murni gangguan jaringan, bukan cacat aplikasi, sehingga
     * navigasi awal diulang beberapa kali sebelum skenario dinyatakan gagal.
     *
     * <p>Perlu dicatat: retry hanya dipasang pada pemanggilan {@code driver.get()},
     * <b>tidak</b> pada assertion. Skenario yang gagal karena aplikasinya memang
     * salah tetap gagal pada percobaan pertama.
     */
    protected void navigateTo(String url) {
        int maxAttempts = ConfigReader.getInt("web.navigation.retry");
        WebDriverException lastError = null;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                driver.get(url);
                return;
            } catch (WebDriverException e) {
                lastError = e;
                System.out.println("[navigateTo] Percobaan " + attempt + "/" + maxAttempts
                        + " gagal membuka " + url + " -> " + firstLineOf(e.getMessage()));
            }
        }
        throw new IllegalStateException(
                "Gagal membuka " + url + " setelah " + maxAttempts + " percobaan", lastError);
    }

    private String firstLineOf(String message) {
        if (message == null) {
            return "(tanpa pesan)";
        }
        return message.split("\n")[0].trim();
    }

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void click(By locator) {
        waitClickable(locator).click();
    }

    protected void type(By locator, String text) {
        WebElement element = waitVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected String textOf(By locator) {
        return waitVisible(locator).getText().trim();
    }

    protected List<String> textsOf(By locator) {
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
        return driver.findElements(locator).stream()
                .map(WebElement::getText)
                .map(String::trim)
                .collect(Collectors.toList());
    }

    protected boolean isDisplayed(By locator) {
        try {
            return waitVisible(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /** Menunggu modal benar-benar selesai animasi fade-in sebelum diisi. */
    protected void waitModalReady(By modalLocator) {
        waitVisible(modalLocator);
        wait.until(ExpectedConditions.attributeContains(modalLocator, "class", "show"));
    }

    /** Menunggu modal tertutup penuh supaya tidak menghalangi klik berikutnya. */
    protected void waitModalClosed(By modalLocator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(modalLocator));
    }

    /**
     * Membaca teks javascript alert lalu menutupnya.
     * Demoblaze memakai alert bawaan browser untuk hampir semua notifikasi.
     */
    protected String readAndAcceptAlert() {
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String text = alert.getText();
        alert.accept();
        return text;
    }
}
