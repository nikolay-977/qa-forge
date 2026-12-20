package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.MouseButton;
import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Div;

@PageObject(name = "Context Menu")
public class ContextMenuPage extends BasePage<ContextMenuPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//div[@id='hot-spot']")
    @Required
    @ElementTitle("Область контекстного меню")
    public Div hotSpot;

    @Override
    protected String path() {
        return "/context_menu";
    }

    

    @Step("Кликаю правой кнопкой мыши по области")
    public ContextMenuPage rightClickHotSpot() {
        hotSpot.click(new Locator.ClickOptions().setButton(MouseButton.RIGHT));
        return this;
    }
}
