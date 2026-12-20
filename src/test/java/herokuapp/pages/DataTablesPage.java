package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Div;

@PageObject(name = "Sortable Data Tables")
public class DataTablesPage extends BasePage<DataTablesPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//table[@id='table1']/tbody/tr")
    @ElementTitle("Строки таблицы 1")
    public Div table1Rows;

    @FindByXpath("//table[@id='table2']/tbody/tr")
    @ElementTitle("Строки таблицы 2")
    public Div table2Rows;

    @Override
    protected String path() {
        return "/tables";
    }

    

    @Step("Проверяю, что в таблице 1 {0} строк")
    public DataTablesPage assertTable1Rows(int expected) {
        table1Rows.assertHasCount(expected);
        return this;
    }

    @Step("Проверяю, что в таблице 2 {0} строк")
    public DataTablesPage assertTable2Rows(int expected) {
        table2Rows.assertHasCount(expected);
        return this;
    }
}
