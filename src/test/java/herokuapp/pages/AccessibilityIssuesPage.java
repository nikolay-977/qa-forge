package herokuapp.pages;

import ru.qaforge.annotation.Required;

import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByXpath;
import ru.qaforge.annotation.PageObject;
import ru.qaforge.element.Div;

@PageObject(name = "Accessibility Issues")
public class AccessibilityIssuesPage extends BasePage<AccessibilityIssuesPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @Override
    protected String path() {
        return "/accessibility_issues";
    }

    

}
