package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Div;

@PageObject(name = "Drag and Drop")
public class DragAndDropPage extends BasePage<DragAndDropPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//div[@id='column-a']")
    @Required
    @ElementTitle("Колонка A")
    public Div columnA;

    @FindByXpath("//div[@id='column-b']")
    @Required
    @ElementTitle("Колонка B")
    public Div columnB;

    @FindByXpath("//div[@id='column-a']/header")
    @ElementTitle("Заголовок колонки A")
    public Div columnAHeader;

    @FindByXpath("//div[@id='column-b']/header")
    @ElementTitle("Заголовок колонки B")
    public Div columnBHeader;

    @Override
    protected String path() {
        return "/drag_and_drop";
    }

    

    @Step("Перетаскиваю колонку A в колонку B")
    public DragAndDropPage dragAtoB() {
        columnA.getLocator().dragTo(columnB.getLocator());
        return this;
    }

    @Step("Проверяю, что колонки поменялись местами (A: '{0}', B: '{1}')")
    public DragAndDropPage assertSwapped(String aText, String bText) {
        columnAHeader.assertHasText(aText);
        columnBHeader.assertHasText(bText);
        return this;
    }
}
