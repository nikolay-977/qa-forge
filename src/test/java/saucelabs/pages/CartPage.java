package saucelabs.pages;

import ru.playwright.factory.element.Button;
import ru.playwright.factory.core.AbstractPage;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.core.PlaywrightPageFactory;
@PageObject(name = "Корзина")
public class CartPage extends AbstractPage {
    @FindByXpath("//div[@class='cart_item']")
    @ElementTitle("Контейнер")
    public Div cartItems;
    @FindByXpath("//button[@data-test='checkout']")
    @ElementTitle("Кнопка Checkout")
    public Button checkoutButton;
    @FindByXpath("//*[@data-test='remove-sauce-labs-backpack']")
    @ElementTitle("Кнопка Remove (Backpack)")
    public Button removeBackpack;
    public int getItemCount() {
        return cartItems.count();
    }
    public CheckoutPage goToCheckout() {
        checkoutButton.clickButton();
        return PlaywrightPageFactory.create(page, CheckoutPage.class);
    }
}
