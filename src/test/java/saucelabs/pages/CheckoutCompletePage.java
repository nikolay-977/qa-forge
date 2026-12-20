package saucelabs.pages;

import ru.qaforge.element.Button;
import ru.qaforge.core.AbstractPage;
import ru.qaforge.element.Div;
import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByXpath;
import ru.qaforge.annotation.PageObject;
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
