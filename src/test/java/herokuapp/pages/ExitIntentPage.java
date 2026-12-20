package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Div;

@PageObject(name = "Exit Intent")
public class ExitIntentPage extends BasePage<ExitIntentPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//div[@id='ouibounce-modal']")
    @ElementTitle("Модальное окно exit-intent")
    public Div exitModal;

    @FindByXpath("//div[@id='ouibounce-modal']//div[@class='modal-footer']")
    @ElementTitle("Кнопка Close модального окна")
    public Div modalClose;

    @Override
    protected String path() {
        return "/exit_intent";
    }

    

    @Step("Увожу курсор за пределы окна (триггер exit-intent)")
    public ExitIntentPage triggerExitIntent() {
        page.waitForCondition(() -> page.locator("#ouibounce-modal").count() > 0);
        page.mouse().move(10, 10);
        page.mouse().move(10, -5);
        return this;
    }

    @Step("Проверяю, что модальное окно exit-intent отображается")
    public ExitIntentPage assertModalVisible() {
        exitModal.assertIsVisible();
        return this;
    }

    @Step("Закрываю модальное окно")
    public ExitIntentPage closeModal() {
        modalClose.click();
        return this;
    }

    @Step("Проверяю, что модальное окно скрыто")
    public ExitIntentPage assertModalHidden() {
        exitModal.assertIsHidden();
        return this;
    }
}
