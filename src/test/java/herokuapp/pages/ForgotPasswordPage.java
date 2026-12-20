package herokuapp.pages;

import ru.qaforge.annotation.Required;

import io.qameta.allure.Step;
import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByXpath;
import ru.qaforge.annotation.PageObject;
import ru.qaforge.element.Button;
import ru.qaforge.element.Div;
import ru.qaforge.element.Input;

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
