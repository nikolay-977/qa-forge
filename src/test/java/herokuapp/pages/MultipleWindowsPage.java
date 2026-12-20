package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import com.microsoft.playwright.Page;
import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.element.Link;

@PageObject(name = "Multiple Windows")
public class MultipleWindowsPage extends BasePage<MultipleWindowsPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//div[@id='content']//a[@href='/windows/new']")
    @Required
    @ElementTitle("Ссылка открытия нового окна")
    public Link openNewWindowLink;

    @Override
    protected String path() {
        return "/windows";
    }

    

    @Step("Нажимаю ссылку и жду открытия нового окна")
    public Page clickAndWaitNewWindow() {
        return page.context().waitForPage(() -> openNewWindowLink.click());
    }
}
