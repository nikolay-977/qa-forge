package herokuapp.pages;

import ru.qaforge.annotation.Required;

import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByXpath;
import ru.qaforge.annotation.PageObject;
import ru.qaforge.element.Div;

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
