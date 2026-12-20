package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Button;
import ru.playwright.factory.element.Div;

@PageObject(name = "Stale Element")
public class StaleElementPage extends BasePage<StaleElementPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//button[@id='rerender']")
    @Required
    @ElementTitle("Кнопка Rebuild the list")
    public Button rerenderButton;

    @FindByXpath("//ul[@id='items']/li")
    @ElementTitle("Элемент списка")
    public Div items;

    @FindByXpath("//p[@id='render-count']")
    @ElementTitle("Счётчик перестроений")
    public Div renderCount;

    @Override
    protected String path() {
        return "/stale_element";
    }

    

    @Step("Перестраиваю список")
    public StaleElementPage clickRebuild() {
        rerenderButton.clickButton();
        return this;
    }

    @Step("Проверяю, что в списке {0} элементов")
    public StaleElementPage assertItemsCount(int expected) {
        items.assertHasCount(expected);
        return this;
    }

    @Step("Проверяю, что счётчик перестроений содержит '{0}'")
    public StaleElementPage assertRenderCountContains(String expected) {
        renderCount.assertContainsText(expected);
        return this;
    }
}
