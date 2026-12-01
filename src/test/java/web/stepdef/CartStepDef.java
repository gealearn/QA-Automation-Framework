package web.stepdef;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;
import web.context.WebContext;
import web.pages.PageObjectManager;

import java.util.Map;

/**
 * Step definition untuk keranjang belanja dan proses checkout Demoblaze.
 */
public class CartStepDef {

    private final PageObjectManager pages;
    private final WebContext context;

    public CartStepDef(PageObjectManager pages, WebContext context) {
        this.pages = pages;
        this.context = context;
    }

    @When("the user adds the product to the cart")
    public void theUserAddsTheProductToTheCart() {
        pages.productDetailPage().addToCart();
        // Alert langsung ditutup di sini supaya tidak memblokir aksi berikutnya,
        // pesannya disimpan untuk diperiksa oleh step assertion.
        context.setLastAlertMessage(pages.productDetailPage().readAlertMessage());
    }

    @When("the user opens the cart page")
    public void theUserOpensTheCartPage() {
        pages.navbar().openCart();
        pages.cartPage().waitUntilLoaded();
    }

    @When("the user removes {string} from the cart")
    public void theUserRemovesFromTheCart(String productName) {
        pages.cartPage().removeProduct(productName);
    }

    @When("the user places the order with:")
    public void theUserPlacesTheOrderWith(Map<String, String> orderData) {
        pages.cartPage().placeOrder();
        pages.orderModal().fillOrderForm(orderData);
        pages.orderModal().purchase();
    }

    @When("the user submits the order form without filling anything")
    public void theUserSubmitsTheOrderFormWithoutFillingAnything() {
        pages.cartPage().placeOrder();
        pages.orderModal().waitUntilReady();
        pages.orderModal().purchase();
        context.setLastAlertMessage(pages.orderModal().readAlertMessage());
    }

    @Then("the cart should contain {string} with price {string}")
    public void theCartShouldContainWithPrice(String productName, String price) {
        Assertions.assertTrue(pages.cartPage().productNames().contains(productName),
                "Produk '" + productName + "' tidak ada di keranjang. Isi: " + pages.cartPage().productNames());
        Assertions.assertEquals(price, pages.cartPage().priceOf(productName),
                "Harga '" + productName + "' di keranjang tidak sesuai");
    }

    @And("the cart total should be {string}")
    public void theCartTotalShouldBe(String expectedTotal) {
        Assertions.assertEquals(expectedTotal, pages.cartPage().totalPrice(),
                "Total belanja tidak sesuai");
    }

    @And("the cart should contain {int} items")
    public void theCartShouldContainItems(int expected) {
        Assertions.assertEquals(expected, pages.cartPage().itemCount(),
                "Jumlah item di keranjang tidak sesuai");
    }

    @Then("the purchase confirmation should be shown with title {string}")
    public void thePurchaseConfirmationShouldBeShownWithTitle(String expectedTitle) {
        Assertions.assertTrue(pages.orderModal().isConfirmationVisible(),
                "Dialog konfirmasi pembelian tidak muncul");
        Assertions.assertEquals(expectedTitle, pages.orderModal().confirmationTitle(),
                "Judul konfirmasi pembelian tidak sesuai");
    }

    @And("the purchase confirmation should mention the amount {string}")
    public void thePurchaseConfirmationShouldMentionTheAmount(String amount) {
        String detail = pages.orderModal().confirmationDetail();
        Assertions.assertTrue(detail.contains(amount),
                "Konfirmasi pembelian tidak memuat nominal '" + amount + "'. Isi: " + detail);
    }
}
