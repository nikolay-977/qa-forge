package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Button;
import ru.playwright.factory.element.Div;

@PageObject(name = "Toasts")
public class ToastsPage extends BasePage<ToastsPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//button[@id='success-toast']")
    @Required
    @ElementTitle("Кнопка Show success toast")
    public Button successToastButton;

    @FindByXpath("//div[@id='toasts']//span[@class='toast-message']")
    @ElementTitle("Текст toast-уведомления")
    public Div toastMessage;

    @Override
    protected String path() {
        return "/toasts";
    }

    

    @Step("Показываю success toast")
    public ToastsPage clickSuccessToast() {
        successToastButton.clickButton();
        return this;
    }

    @Step("Проверяю, что toast содержит '{0}'")
    public ToastsPage assertToastContains(String expected) {
        toastMessage.assertContainsText(expected);
        return this;
    }
}
