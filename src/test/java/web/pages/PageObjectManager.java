package web.pages;

/**
 * Factory terpusat untuk seluruh Page Object (Page Object Manager pattern).
 * Step definition tidak pernah memanggil new SomePage(driver) sendiri, dan
 * page object baru dibuat hanya ketika benar-benar dipakai (lazy). Instance-nya
 * di-inject PicoContainer per skenario supaya tidak ada page object basi yang
 * masih memegang driver dari skenario sebelumnya.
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
