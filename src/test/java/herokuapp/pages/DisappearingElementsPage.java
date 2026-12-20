package herokuapp.pages;

import ru.qaforge.annotation.Required;

import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByXpath;
import ru.qaforge.annotation.PageObject;
import ru.qaforge.element.Div;

@PageObject(name = "Disappearing Elements")
public class DisappearingElementsPage extends BasePage<DisappearingElementsPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @Override
    protected String path() {
        return "/disappearing_elements";
    }

    

}
