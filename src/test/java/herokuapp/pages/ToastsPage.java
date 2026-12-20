package herokuapp.pages;

import ru.qaforge.annotation.Required;

import io.qameta.allure.Step;
import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByXpath;
import ru.qaforge.annotation.PageObject;
import ru.qaforge.element.Button;
import ru.qaforge.element.Div;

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
