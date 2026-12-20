package herokuapp.pages;

import ru.qaforge.annotation.Required;

import io.qameta.allure.Step;
import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByXpath;
import ru.qaforge.annotation.PageObject;
import ru.qaforge.element.Div;
import ru.qaforge.element.Link;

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
