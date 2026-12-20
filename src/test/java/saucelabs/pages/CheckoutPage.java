package saucelabs.pages;

import ru.qaforge.element.Button;
import ru.qaforge.core.AbstractPage;
import ru.qaforge.element.Div;
import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByXpath;
import ru.qaforge.element.Input;
import ru.qaforge.annotation.PageObject;
import ru.qaforge.core.PlaywrightPageFactory;

@PageObject(name = "Оформление заказа")
public class CheckoutPage extends AbstractPage {
    @FindByXpath("//*[@data-test='firstName']")
    @ElementTitle("Имя")
    public Input firstName;
    @FindByXpath("//*[@data-test='lastName']")
    @ElementTitle("Фамилия")
    public Input lastName;
    @FindByXpath("//*[@data-test='postalCode']")
    @ElementTitle("Почтовый индекс")
    public Input postalCode;
    @FindByXpath("//*[@data-test='continue']")
    @ElementTitle("Кнопка Continue")
    public Button continueButton;
    @FindByXpath("//*[@data-test='finish']")
    @ElementTitle("Кнопка Finish")
    public Button finishButton;
    @FindByXpath("//div[@class='summary_total_label']")
    @ElementTitle("Итоговая сумма")
    public Div total;

    public CheckoutPage fillShipping(String first, String last, String zip) {
        firstName.fillSequentially(first);
        lastName.fillSequentially(last);
        postalCode.fillSequentially(zip);
        return this;
    }

    public CheckoutPage continueCheckout() {
        continueButton.clickButton();
        return this;
    }

    public CheckoutCompletePage finish() {
        finishButton.clickButton();
        return PlaywrightPageFactory.create(page, CheckoutCompletePage.class);
    }

    public String getTotal() {
        return total.getText();
    }
}
