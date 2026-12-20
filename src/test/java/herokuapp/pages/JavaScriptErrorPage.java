package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Div;

@PageObject(name = "JavaScript onload event error")
public class JavaScriptErrorPage extends BasePage<JavaScriptErrorPage> {

    @FindByXpath("//body/p")
    @Required
    @ElementTitle("Текст ошибки JavaScript")
    public Div errorText;

    @Override
    protected String path() {
        return "/javascript_error";
    }
}
