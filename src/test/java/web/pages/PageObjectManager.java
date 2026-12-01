package web.pages;

/**
 * Factory terpusat untuk seluruh Page Object (Page Object Manager pattern).
 *
 * <p>Keuntungannya:
 * <ul>
 *     <li>Step definition tidak pernah memanggil {@code new SomePage(driver)} sendiri,
 *         sehingga pembuatan page object konsisten di satu tempat.</li>
 *     <li><i>Lazy initialization</i>: page object baru dibuat ketika benar-benar
 *         dipakai, jadi skenario yang hanya menyentuh login tidak ikut
 *         menginstansiasi halaman keranjang.</li>
 *     <li>Instance-nya di-inject PicoContainer per skenario, sehingga tidak ada
 *         page object basi yang masih memegang driver dari skenario sebelumnya.</li>
 * </ul>
 */
public class PageObjectManager {

    private NavbarPage navbarPage;
    private HomePage homePage;
    private LoginModalPage loginModalPage;
    private SignUpModalPage signUpModalPage;
    private ProductDetailPage productDetailPage;
    private CartPage cartPage;
    private OrderModalPage orderModalPage;

    public NavbarPage navbar() {
        if (navbarPage == null) {
            navbarPage = new NavbarPage();
        }
        return navbarPage;
    }

    public HomePage homePage() {
        if (homePage == null) {
            homePage = new HomePage();
        }
        return homePage;
    }

    public LoginModalPage loginModal() {
        if (loginModalPage == null) {
            loginModalPage = new LoginModalPage();
        }
        return loginModalPage;
    }

    public SignUpModalPage signUpModal() {
        if (signUpModalPage == null) {
            signUpModalPage = new SignUpModalPage();
        }
        return signUpModalPage;
    }

    public ProductDetailPage productDetailPage() {
        if (productDetailPage == null) {
            productDetailPage = new ProductDetailPage();
        }
        return productDetailPage;
    }

    public CartPage cartPage() {
        if (cartPage == null) {
            cartPage = new CartPage();
        }
        return cartPage;
    }

    public OrderModalPage orderModal() {
        if (orderModalPage == null) {
            orderModalPage = new OrderModalPage();
        }
        return orderModalPage;
    }
}
