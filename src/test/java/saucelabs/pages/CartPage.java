package saucelabs.pages;

import ru.qaforge.element.Button;
import ru.qaforge.core.AbstractPage;
import ru.qaforge.element.Div;
import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByXpath;
import ru.qaforge.annotation.PageObject;
import ru.qaforge.core.PlaywrightPageFactory;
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
