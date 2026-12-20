package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Button;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.element.Input;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@PageObject(name = "Two-Factor Login")
public class TwoFactorLoginPage extends BasePage<TwoFactorLoginPage> {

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

    @FindByXpath("//form[@id='two-factor-login']/button[@type='submit']")
    @Required
    @ElementTitle("Кнопка Next")
    public Button nextButton;

    @Override
    protected String path() {
        return "/two_factor";
    }

    

    @Step("Ввожу логин '{0}' и пароль")
    public TwoFactorLoginPage login(String user, String pass) {
        username.fill(user);
        password.fillMasked(pass);
        nextButton.clickButton();
        return this;
    }

    @Step("Проверяю, что открыта страница ввода одноразового кода")
    public TwoFactorLoginPage assertCodeRequested() {
        assertThat(page).hasURL(Pattern.compile(".*/two_factor/code"));
        assertThat(page.locator("#content")).containsText("Enter Your Code");
        return this;
    }
}
