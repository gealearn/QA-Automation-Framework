package web.stepdef;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;
import web.context.WebContext;
import web.pages.PageObjectManager;

import java.util.List;

/**
 * Step definition untuk katalog dan detail produk Demoblaze.
 */
public class ProductStepDef {

    private final PageObjectManager pages;
    private final WebContext context;

    public ProductStepDef(PageObjectManager pages, WebContext context) {
        this.pages = pages;
        this.context = context;
    }

    @When("the user selects the {string} category")
    public void theUserSelectsTheCategory(String category) {
        pages.homePage().selectCategory(category);
    }

    @When("the user opens the product detail of {string}")
    public void theUserOpensTheProductDetailOf(String productName) {
        pages.homePage().openProductDetail(productName);
        context.setSelectedProductName(pages.productDetailPage().productName());
        context.setSelectedProductPrice(pages.productDetailPage().productPrice());
    }

    @Then("the product list should contain {int} products")
    public void theProductListShouldContainProducts(int expected) {
        Assertions.assertEquals(expected, pages.homePage().productCount(),
                "Jumlah produk yang tampil tidak sesuai. Produk: " + pages.homePage().productNames());
    }

    @And("the product list should contain:")
    public void theProductListShouldContain(List<String> expectedProducts) {
        List<String> actual = pages.homePage().productNames();
        for (String expected : expectedProducts) {
            Assertions.assertTrue(actual.contains(expected),
                    "Produk '" + expected + "' tidak ada pada daftar. Daftar saat ini: " + actual);
        }
    }

    @And("the product list should not contain {string}")
    public void theProductListShouldNotContain(String productName) {
        Assertions.assertFalse(pages.homePage().productNames().contains(productName),
                "Produk '" + productName + "' seharusnya tidak tampil pada kategori ini");
    }

    @Then("the product detail should show the name {string} and price {string}")
    public void theProductDetailShouldShowTheNameAndPrice(String name, String price) {
        Assertions.assertEquals(name, pages.productDetailPage().productName(),
                "Nama produk pada halaman detail tidak sesuai");
        Assertions.assertEquals(price, pages.productDetailPage().productPrice(),
                "Harga produk pada halaman detail tidak sesuai");
    }

    @And("the product description should be visible")
    public void theProductDescriptionShouldBeVisible() {
        Assertions.assertTrue(pages.productDetailPage().isDescriptionVisible(),
                "Deskripsi produk tidak tampil pada halaman detail");
    }
}
