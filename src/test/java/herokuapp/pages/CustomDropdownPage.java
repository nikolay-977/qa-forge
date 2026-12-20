package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Div;

@PageObject(name = "Custom Dropdown")
public class CustomDropdownPage extends BasePage<CustomDropdownPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//div[@id='fruit-combo']")
    @Required
    @ElementTitle("Комбобокс выбора фрукта")
    public Div combo;

    @FindByXpath("//div[@id='fruit-banana']")
    @ElementTitle("Опция Banana")
    public Div bananaOption;

    @FindByXpath("//p[@id='result']")
    @ElementTitle("Результат выбора")
    public Div result;

    @Override
    protected String path() {
        return "/custom_dropdown";
    }

    

    @Step("Открываю выпадающий список")
    public CustomDropdownPage openDropdown() {
        combo.click();
        return this;
    }

    @Step("Выбираю фрукт Banana")
    public CustomDropdownPage selectBanana() {
        bananaOption.click();
        return this;
    }

    @Step("Проверяю, что выбран фрукт '{0}'")
    public CustomDropdownPage assertSelected(String value) {
        result.assertContainsText("Selected: " + value);
        return this;
    }
}
