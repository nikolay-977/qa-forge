package herokuapp.pages;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.annotation.Required;
import ru.playwright.factory.element.Div;

@PageObject(name = "Nested Frames")
public class NestedFramesPage extends BasePage<NestedFramesPage> {

    @FindByXpath("//frame[@name='frame-top']")
    @Required
    @ElementTitle("Верхний фрейм")
    public Div frameTop;

    @Override
    protected String path() {
        return "/nested_frames";
    }
}
