package saucelabs.pages;

import com.microsoft.playwright.options.AriaRole;
import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByPlaceholder;
import ru.qaforge.annotation.FindByRole;
import ru.qaforge.annotation.FindByXpath;
import ru.qaforge.annotation.PageObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.qaforge.config.TestConfigProvider;
import ru.qaforge.core.AbstractPage;
import ru.qaforge.element.Button;
import ru.qaforge.element.Div;
import ru.qaforge.element.Input;

/**
 * Страница авторизации saucedemo.com.
 */
@PageObject(name = "Страница входа Sauce Demo")
public class LoginPage extends AbstractPage {

    private static final Logger log = LoggerFactory.getLogger(LoginPage.class);

    @FindByPlaceholder("Username")
    @ElementTitle("Поле логина")
    public Input username;

    @FindByPlaceholder("Password")
    @ElementTitle("Поле пароля")
    public Input password;

    @FindByRole(role = AriaRole.BUTTON, name = "Login")
    @ElementTitle("Кнопка логина")
    public Button loginButton;

    @FindByXpath("//*[@data-test='error']")
    @ElementTitle("Сообщение об ошибке")
    public Div errorMessage;

    public LoginPage open() {
        String url = TestConfigProvider.get().saucedemoUrl() + "/";
        log.info("Открываю страницу входа Sauce Demo: {}", url);
        page.navigate(url);
        return this;
    }

    public void login(String user, String pass) {
        username.fillSequentially(user);
        password.fillSequentiallyMasked(pass);
        loginButton.clickButton();
        page.waitForLoadState();
    }

    public String getErrorMessage() {
        return errorMessage.getText();
    }
}