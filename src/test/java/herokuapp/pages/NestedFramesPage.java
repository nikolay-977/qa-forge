package herokuapp.pages;

import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByXpath;
import ru.qaforge.annotation.PageObject;
import ru.qaforge.annotation.Required;
import ru.qaforge.element.Div;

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
