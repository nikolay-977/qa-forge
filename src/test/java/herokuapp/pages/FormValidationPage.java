package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Button;
import ru.playwright.factory.element.CheckBox;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.element.Input;

@PageObject(name = "Form Validation")
public class FormValidationPage extends BasePage<FormValidationPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//input[@id='username']")
    @Required
    @ElementTitle("Поле Username")
    public Input username;

    @FindByXpath("//input[@id='email']")
    @Required
    @ElementTitle("Поле Email")
    public Input email;

    @FindByXpath("//input[@id='age']")
    @Required
    @ElementTitle("Поле Age")
    public Input age;

    @FindByXpath("//input[@id='password']")
    @Required
    @ElementTitle("Поле Password")
    public Input password;

    @FindByXpath("//input[@id='terms']")
    @Required
    @ElementTitle("Чекбокс I accept the terms")
    public CheckBox terms;

    @FindByXpath("//form[@id='signup']//button[@type='submit']")
    @Required
    @ElementTitle("Кнопка Create account")
    public Button submitButton;

    @FindByXpath("//p[@id='result']")
    @ElementTitle("Результат отправки формы")
    public Div result;

    @FindByXpath("//span[@id='username-error']")
    @ElementTitle("Ошибка поля Username")
    public Div usernameError;

    @Override
    protected String path() {
        return "/form_validation";
    }

    

    @Step("Заполняю форму: username='{0}', email='{1}', age='{2}', password='{3}'")
    public FormValidationPage fillForm(String user, String mail, String userAge, String pass) {
        username.fill(user);
        email.fill(mail);
        age.fill(userAge);
        password.fill(pass);
        terms.check();
        return this;
    }

    @Step("Отправляю форму регистрации")
    public FormValidationPage submit() {
        submitButton.clickButton();
        return this;
    }

    @Step("Проверяю результат отправки формы: '{0}'")
    public FormValidationPage assertResultContains(String expected) {
        result.assertContainsText(expected);
        return this;
    }

    @Step("Проверяю ошибку поля Username: '{0}'")
    public FormValidationPage assertUsernameError(String expected) {
        usernameError.assertContainsText(expected);
        return this;
    }
}
