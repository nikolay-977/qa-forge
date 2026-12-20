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
import ru.playwright.factory.element.RadioButton;
import ru.playwright.factory.element.Select;
import ru.playwright.factory.element.TextArea;

@PageObject(name = "Large Form")
public class LargeFormPage extends BasePage<LargeFormPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//input[@id='first-name']")
    @Required
    @ElementTitle("Поле First name")
    public Input firstName;

    @FindByXpath("//input[@id='last-name']")
    @Required
    @ElementTitle("Поле Last name")
    public Input lastName;

    @FindByXpath("//input[@name='email']")
    @Required
    @ElementTitle("Поле Email")
    public Input email;

    @FindByXpath("//input[@name='password']")
    @Required
    @ElementTitle("Поле Password")
    public Input password;

    @FindByXpath("//input[@name='nickname']")
    @ElementTitle("Поле Nickname")
    public Input nickname;

    @FindByXpath("//input[@id='birthday']")
    @ElementTitle("Поле Birthday")
    public Input birthday;

    @FindByXpath("//input[@name='age']")
    @ElementTitle("Поле Age")
    public Input age;

    @FindByXpath("//select[@id='country']")
    @Required
    @ElementTitle("Выпадающий список Country")
    public Select country;

    @FindByXpath("//select[@name='languages[]']")
    @ElementTitle("Выпадающий список Languages")
    public Select languages;

    @FindByXpath("//textarea[@id='bio']")
    @ElementTitle("Поле About you")
    public TextArea bio;

    @FindByXpath("//input[@name='contact' and @value='phone']")
    @ElementTitle("Радиокнопка Phone")
    public RadioButton contactPhone;

    @FindByXpath("//input[@name='interests[]' and @value='testing']")
    @ElementTitle("Чекбокс Testing")
    public CheckBox interestTesting;

    @FindByXpath("//input[@name='interests[]' and @value='automation']")
    @ElementTitle("Чекбокс Automation")
    public CheckBox interestAutomation;

    @FindByXpath("//input[@id='experience']")
    @ElementTitle("Слайдер Years of experience")
    public Input experience;

    @FindByXpath("//span[@id='experience-value']")
    @ElementTitle("Значение Years of experience")
    public Div experienceValue;

    @FindByXpath("//input[@id='terms']")
    @Required
    @ElementTitle("Чекбокс I accept the terms")
    public CheckBox terms;

    @FindByXpath("//button[@id='submit']")
    @Required
    @ElementTitle("Кнопка Submit")
    public Button submitButton;

    @FindByXpath("//div[@id='content']")
    @ElementTitle("Содержимое страницы")
    public Div content;

    @Override
    protected String path() {
        return "/large_form";
    }

    

    @Step("Заполняю форму: имя '{0}', фамилия '{1}', страна '{2}'")
    public LargeFormPage fillBasic(String first, String last, String countryValue) {
        firstName.fill(first);
        lastName.fill(last);
        email.fill("user@example.com");
        password.fillMasked("secret123");
        country.selectByValue(countryValue);
        terms.check();
        return this;
    }

    @Step("Устанавливаю опыт работы: {0}")
    public LargeFormPage setExperience(String years) {
        experience.getLocator().evaluate(
                "(el, v) => { el.value = v; el.dispatchEvent(new Event('input', {bubbles: true})); }",
                years);
        return this;
    }

    @Step("Отправляю форму")
    public LargeFormPage submit() {
        submitButton.clickButton();
        return this;
    }

    @Step("Проверяю, что форма отправлена с именем '{0}'")
    public LargeFormPage assertSubmittedFor(String first) {
        content.assertContainsText("Form Submitted");
        content.assertContainsText("first_name" + first);
        return this;
    }
}
