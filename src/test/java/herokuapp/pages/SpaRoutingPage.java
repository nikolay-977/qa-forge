package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.element.Link;

@PageObject(name = "SPA Routing")
public class SpaRoutingPage extends BasePage<SpaRoutingPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//nav[@id='spa-nav']/a[@data-view='about']")
    @Required
    @ElementTitle("Ссылка About")
    public Link aboutLink;

    @FindByXpath("//h4[@id='view-title']")
    @ElementTitle("Заголовок текущего представления")
    public Div viewTitle;

    @FindByXpath("//p[@id='view-text']")
    @ElementTitle("Текст текущего представления")
    public Div viewText;

    @Override
    protected String path() {
        return "/spa";
    }

    

    @Step("Перехожу в представление About")
    public SpaRoutingPage clickAbout() {
        aboutLink.click();
        return this;
    }

    @Step("Проверяю, что открыто представление About")
    public SpaRoutingPage assertAboutView() {
        viewTitle.assertContainsText("About");
        viewText.assertContainsText("This view was drawn by JavaScript.");
        return this;
    }
}
