package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.element.Select;

@PageObject(name = "Multiple Select Dropdown List")
public class MultipleDropdownPage extends BasePage<MultipleDropdownPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//select[@id='multiple-dropdown']")
    @Required
    @ElementTitle("Мультивыпадающий список")
    public Select multipleDropdown;

    @Override
    protected String path() {
        return "/multiple_dropdown";
    }

    

    @Step("Выбираю опции: {0}")
    public MultipleDropdownPage selectOptions(String... values) {
        multipleDropdown.selectOption(values);
        return this;
    }

    @Step("Проверяю, что выбраны значения: {0}")
    public MultipleDropdownPage assertSelectedValues(String... values) {
        com.microsoft.playwright.assertions.PlaywrightAssertions
                .assertThat(multipleDropdown.getLocator())
                .hasValues(values);
        return this;
    }
}
