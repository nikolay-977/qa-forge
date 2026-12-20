package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Div;

@PageObject(name = "SVG")
public class SvgPage extends BasePage<SvgPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//*[@id='bar-apples']")
    @Required
    @ElementTitle("Столбец Apples на диаграмме")
    public Div applesBar;

    @FindByXpath("//p[@id='result']")
    @ElementTitle("Результат выбора элемента диаграммы")
    public Div result;

    @Override
    protected String path() {
        return "/svg";
    }

    

    @Step("Кликаю по столбцу Apples на диаграмме")
    public SvgPage clickApplesBar() {
        applesBar.click();
        return this;
    }

    @Step("Проверяю, что результат содержит '{0}'")
    public SvgPage assertResultContains(String expected) {
        result.assertContainsText(expected);
        return this;
    }
}
