package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Button;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.element.Input;
import ru.playwright.factory.element.Select;

@PageObject(name = "Slow & Failing API")
public class SlowFailingApiPage extends BasePage<SlowFailingApiPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//input[@id='delay']")
    @Required
    @ElementTitle("Поле Delay")
    public Input delayInput;

    @FindByXpath("//input[@id='fail']")
    @Required
    @ElementTitle("Поле Fail count")
    public Input failInput;

    @FindByXpath("//select[@id='status']")
    @ElementTitle("Выпадающий список Error status")
    public Select statusSelect;

    @FindByXpath("//button[@id='call-api']")
    @Required
    @ElementTitle("Кнопка Call the API")
    public Button callApiButton;

    @FindByXpath("//p[@id='status-text']")
    @Required
    @ElementTitle("Статус вызова API")
    public Div statusText;

    @FindByXpath("//ol[@id='attempts']")
    @ElementTitle("Список попыток")
    public Div attempts;

    @Override
    protected String path() {
        return "/slow_api";
    }

    

    @Step("Настраиваю вызов API: задержка {0} мс, неудачных попыток {1}")
    public SlowFailingApiPage configure(String delayMs, String failCount) {
        delayInput.fill(delayMs);
        failInput.fill(failCount);
        return this;
    }

    @Step("Вызываю API")
    public SlowFailingApiPage callApi() {
        callApiButton.clickButton();
        return this;
    }

    @Step("Проверяю, что API вернул успешный ответ")
    public SlowFailingApiPage assertSuccess() {
        page.waitForFunction("() => document.getElementById('status-text').textContent.startsWith('Data loaded')");
        statusText.assertContainsText("Data loaded");
        return this;
    }
}
