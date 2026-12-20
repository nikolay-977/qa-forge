package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Div;

@PageObject(name = "Hovers")
public class HoversPage extends BasePage<HoversPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//div[@class='figure']")
    @ElementTitle("Фигура пользователя")
    public Div figures;

    @FindByXpath("(//div[@class='figure'])[1]//div[@class='figcaption']")
    @ElementTitle("Подпись первой фигуры")
    public Div firstCaption;

    @Override
    protected String path() {
        return "/hovers";
    }

    

    @Step("Навожу курсор на первую фигуру")
    public HoversPage hoverFirstFigure() {
        figures.first().hover();
        return this;
    }

    @Step("Проверяю, что отображается подпись '{0}'")
    public HoversPage assertFirstCaptionContains(String expected) {
        firstCaption.assertIsVisible();
        firstCaption.assertContainsText(expected);
        return this;
    }
}
