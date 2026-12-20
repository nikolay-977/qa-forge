package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.element.Input;

@PageObject(name = "Key Presses")
public class KeyPressesPage extends BasePage<KeyPressesPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//input[@id='target']")
    @Required
    @ElementTitle("Поле ввода")
    public Input target;

    @FindByXpath("//p[@id='result']")
    @ElementTitle("Результат нажатия клавиши")
    public Div result;

    @Override
    protected String path() {
        return "/key_presses";
    }

    

    @Step("Нажимаю клавишу '{0}'")
    public KeyPressesPage pressKey(String key) {
        target.press(key);
        return this;
    }

    @Step("Проверяю, что результат содержит '{0}'")
    public KeyPressesPage assertResultContains(String expected) {
        result.assertContainsText(expected);
        return this;
    }
}
