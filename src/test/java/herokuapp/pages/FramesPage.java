package herokuapp.pages;

import ru.qaforge.annotation.Required;

import io.qameta.allure.Step;
import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByXpath;
import ru.qaforge.annotation.PageObject;
import ru.qaforge.element.Div;
import ru.qaforge.element.Link;

@PageObject(name = "Frames")
public class FramesPage extends BasePage<FramesPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//a[@href='/nested_frames']")
    @Required
    @ElementTitle("Ссылка Nested Frames")
    public Link nestedFramesLink;

    @FindByXpath("//a[@href='/iframe']")
    @Required
    @ElementTitle("Ссылка iFrame")
    public Link iframeLink;

    @Override
    protected String path() {
        return "/frames";
    }

    

    @Step("Проверяю, что ссылки на фреймы доступны")
    public FramesPage assertLinksVisible() {
        nestedFramesLink.assertIsVisible();
        iframeLink.assertIsVisible();
        return this;
    }
}
