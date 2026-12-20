package saucelabs.tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.playwright.factory.core.PlaywrightPageFactory;
import saucelabs.pages.CartPage;
import saucelabs.pages.CheckoutCompletePage;
import saucelabs.pages.CheckoutPage;
import saucelabs.pages.InventoryPage;
import saucelabs.pages.LoginPage;

import java.util.regex.Pattern;

class SauceDemoTest extends BaseTest {

    LoginPage loginPage;
    InventoryPage inventoryPage;

    @BeforeEach
    void precondition() {
        loginPage = PlaywrightPageFactory.create(page, LoginPage.class);
    }

    @Test
    @DisplayName("Успешный вход: открывается каталог с 6 товарами")
    void successfulLogin() {
        loginPage.open();
        loginPage.login(config.saucedemoStandardUsername(), config.saucedemoStandardPassword());

        inventoryPage = PlaywrightPageFactory.create(page, InventoryPage.class);

        // Проверки из обёрток
        inventoryPage.inventoryList.assertHasCount(6);
        inventoryPage.cartLink.assertIsVisible();
        inventoryPage.sortSelect.assertIsEnabled();
    }

    @Test
    @DisplayName("Неуспешный вход: выводится сообщение об ошибке")
    void failedLoginShowsError() {
        loginPage.open();
        loginPage.login(config.saucedemoLockedUsername(), config.saucedemoLockedPassword());

        loginPage.errorMessage.assertIsVisible();
        loginPage.errorMessage.assertContainsText(Pattern.compile("locked"));
    }

    @Test
    @DisplayName("Добавление товара: счётчик корзины и содержимое корзины")
    void addToCartAndVerifyBadge() {
        loginPage.open();
        loginPage.login(config.saucedemoStandardUsername(), config.saucedemoStandardPassword());

        inventoryPage = PlaywrightPageFactory.create(page, InventoryPage.class);
        inventoryPage.addBackpackToCart();

        inventoryPage.cartBadge.assertHasText("1");

        CartPage cartPage = inventoryPage.goToCart();
        cartPage.cartItems.assertHasCount(1);
        cartPage.checkoutButton.assertIsVisible();
    }

    @Test
    @DisplayName("Полный путь: логин → корзина → оформление → подтверждение")
    void fullPurchaseFlow() {
        loginPage.open();
        loginPage.login(config.saucedemoStandardUsername(), config.saucedemoStandardPassword());

        inventoryPage = PlaywrightPageFactory.create(page, InventoryPage.class);
        inventoryPage.addBackpackToCart();

        CartPage cartPage = inventoryPage.goToCart();
        CheckoutPage checkout = cartPage.goToCheckout();

        checkout.fillShipping("Иван", "Тестов", "123456");
        checkout.continueCheckout();

        // Проверка из обёртки: итоговая сумма выводится
        checkout.total.assertHasText(Pattern.compile("Total: \\$"));

        CheckoutCompletePage completePage = checkout.finish();
        completePage.completeHeader
                .assertIsVisible()
                .assertHasText("Thank you for your order!");
    }
}