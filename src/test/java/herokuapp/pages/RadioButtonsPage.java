package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.element.RadioButton;

@PageObject(name = "Radio Buttons")
public class RadioButtonsPage extends BasePage<RadioButtonsPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//input[@id='green']")
    @Required
    @ElementTitle("Радиокнопка Green")
    public RadioButton greenRadio;

    @FindByXpath("//input[@name='sport' and @value='football']")
    @Required
    @ElementTitle("Радиокнопка Football")
    public RadioButton footballRadio;

    @FindByXpath("//p[@id='result']")
    @ElementTitle("Результат выбора")
    public Div result;

    @Override
    protected String path() {
        return "/radio_buttons";
    }

    

    @Step("Выбираю цвет Green")
    public RadioButtonsPage selectGreen() {
        greenRadio.select();
        return this;
    }

    @Step("Выбираю спорт Football")
    public RadioButtonsPage selectFootball() {
        footballRadio.select();
        return this;
    }

    @Step("Проверяю, что результат содержит '{0}'")
    public RadioButtonsPage assertResultContains(String expected) {
        result.assertContainsText(expected);
        return this;
    }
}
