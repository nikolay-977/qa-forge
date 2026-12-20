package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Div;

@PageObject(name = "Virtualized List")
public class VirtualizedListPage extends BasePage<VirtualizedListPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//div[contains(@class, 'virtual-row')]")
    @ElementTitle("Строка виртуального списка")
    public Div rows;

    @FindByXpath("//p[@id='rendered-range']")
    @ElementTitle("Диапазон отрисованных строк")
    public Div renderedRange;

    @Override
    protected String path() {
        return "/virtual_list";
    }

    

    @Step("Проверяю, что строки списка отрисованы")
    public VirtualizedListPage assertRowsRendered() {
        rows.first().assertIsVisible();
        renderedRange.assertContainsText("Rows in the DOM");
        return this;
    }
}
