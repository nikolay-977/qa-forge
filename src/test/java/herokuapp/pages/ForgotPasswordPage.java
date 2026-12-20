package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Button;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.element.Input;

@PageObject(name = "Forgot Password")
public class ForgotPasswordPage extends BasePage<ForgotPasswordPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//input[@id='email']")
    @Required
    @ElementTitle("Поле E-mail")
    public Input emailInput;

    @FindByXpath("//button[@id='form_submit']")
    @Required
    @ElementTitle("Кнопка Retrieve password")
    public Button retrievePasswordButton;

    @FindByXpath("//div[@id='content']")
    @ElementTitle("Содержимое страницы результата")
    public Div content;

    @Override
    protected String path() {
        return "/forgot_password";
    }

    

    @Step("Отправляю запрос восстановления пароля для '{0}'")
    public ForgotPasswordPage retrievePassword(String email) {
        emailInput.fill(email);
        retrievePasswordButton.clickButton();
        return this;
    }

    @Step("Проверяю, что пароль отправлен")
    public ForgotPasswordPage assertEmailSent() {
        content.assertContainsText("Your e-mail's been sent!");
        return this;
    }
}
