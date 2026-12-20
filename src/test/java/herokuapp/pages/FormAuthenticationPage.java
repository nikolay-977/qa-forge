package herokuapp.pages;

import static io.qameta.allure.model.Parameter.Mode.MASKED;
import ru.qaforge.annotation.Required;

import io.qameta.allure.Param;
import io.qameta.allure.Step;
import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByXpath;
import ru.qaforge.annotation.PageObject;
import ru.qaforge.element.Button;
import ru.qaforge.element.Div;
import ru.qaforge.element.Input;

@PageObject(name = "Form Authentication")

public class FormAuthenticationPage extends BasePage<FormAuthenticationPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//input[@id='username']")
    @Required
    @ElementTitle("Поле логина")
    public Input username;

    @FindByXpath("//input[@id='password']")
    @Required
    @ElementTitle("Поле пароля")
    public Input password;

    @FindByXpath("//form[@id='login']/button[@type='submit']")
    @Required
    @ElementTitle("Кнопка Login")
    public Button loginButton;

    @FindByXpath("//*[@id='flash']")
    @ElementTitle("Сообщение о результате входа")
    public Div flashMessage;

    @Override
    protected String path() {
        return "/login";
    }

    

    @Step("Выполняю вход пользователя '{0}'")
    public FormAuthenticationPage login(String user, @Param(mode = MASKED) String pass) {
        username.fill(user);
        password.fillMasked(pass);
        loginButton.clickButton();
        return this;
    }

    @Step("Проверяю, что вход выполнен успешно")
    public FormAuthenticationPage assertLoginSuccess() {
        heading.assertContainsText("Secure Area");
        return this;
    }

    @Step("Проверяю, что показано сообщение об ошибке входа")
    public FormAuthenticationPage assertLoginError(String expected) {
        flashMessage.assertIsVisible();
        flashMessage.assertContainsText(expected);
        return this;
    }
}
