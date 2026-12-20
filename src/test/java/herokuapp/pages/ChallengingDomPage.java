package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Div;

@PageObject(name = "Challenging DOM")
public class ChallengingDomPage extends BasePage<ChallengingDomPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//table/tbody/tr")
    @ElementTitle("Строки таблицы")
    public Div rows;

    @FindByXpath("//table/tbody/tr[1]/td[1]")
    @ElementTitle("Первая ячейка таблицы")
    public Div firstCell;

    @Override
    protected String path() {
        return "/challenging_dom";
    }

    

    @Step("Проверяю, что таблица содержит {0} строк")
    public ChallengingDomPage assertRowsCount(int expected) {
        rows.assertHasCount(expected);
        return this;
    }

    @Step("Проверяю текст первой ячейки таблицы")
    public ChallengingDomPage assertFirstCell(String expected) {
        firstCell.assertContainsText(expected);
        return this;
    }
}
