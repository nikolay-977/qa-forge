package saucelabs.pages;

import ru.playwright.factory.element.Button;
import ru.playwright.factory.core.AbstractPage;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
@PageObject(name = "Заказ оформлен")
public class CheckoutCompletePage extends AbstractPage {
    @FindByXpath("//*[@data-test='checkout-complete-container']")
    @ElementTitle("Контейнер")
    public Div completeContainer;
    @FindByXpath("//*[@data-test='complete-header']")
    @ElementTitle("Заголовок подтверждения")
    public Div completeHeader;
    @FindByXpath("//*[@data-test='back-to-products']")
    @ElementTitle("Back to products")
    public Button backToProducts;
}
