package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.element.Input;

@PageObject(name = "Autocomplete")
public class AutocompletePage extends BasePage<AutocompletePage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//input[@id='autocomplete']")
    @Required
    @ElementTitle("Поле автодополнения")
    public Input autocompleteInput;

    @FindByXpath("//ul[@id='suggestions']/li")
    @ElementTitle("Подсказка")
    public Div suggestions;

    @FindByXpath("//p[@id='selected']")
    @ElementTitle("Выбранное значение")
    public Div selected;

    @Override
    protected String path() {
        return "/autocomplete";
    }

    

    @Step("Ввожу начало названия фрукта: '{0}'")
    public AutocompletePage typeQuery(String text) {
        autocompleteInput.fill(text);
        return this;
    }

    @Step("Выбираю первую подсказку")
    public AutocompletePage selectFirstSuggestion() {
        suggestions.first().waitFor();
        suggestions.first().dispatchEvent("mousedown");
        return this;
    }

    @Step("Проверяю, что выбрано значение '{0}'")
    public AutocompletePage assertSelected(String value) {
        selected.assertContainsText("You selected: " + value);
        return this;
    }
}
