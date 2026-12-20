package herokuapp.pages;

import ru.qaforge.annotation.Required;

import io.qameta.allure.Step;
import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByXpath;
import ru.qaforge.annotation.PageObject;
import ru.qaforge.element.Div;

@PageObject(name = "Canvas")
public class CanvasPage extends BasePage<CanvasPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//canvas[@id='canvas']")
    @Required
    @ElementTitle("Холст")
    public Div canvas;

    @FindByXpath("//p[@id='canvas-log']")
    @ElementTitle("Лог холста")
    public Div canvasLog;

    @Override
    protected String path() {
        return "/canvas";
    }

    

    @Step("Кликаю по холсту")
    public CanvasPage clickCanvas() {
        canvas.click();
        return this;
    }

    @Step("Проверяю, что клик по холсту зафиксирован")
    public CanvasPage assertClickLogged() {
        canvasLog.assertContainsText("Clicked at");
        return this;
    }
}
