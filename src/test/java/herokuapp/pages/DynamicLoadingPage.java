package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.config.TestConfigProvider;
import ru.playwright.factory.element.Button;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.element.Link;
import com.microsoft.playwright.assertions.LocatorAssertions;

@PageObject(name = "Dynamic Loading")
public class DynamicLoadingPage extends BasePage<DynamicLoadingPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//a[contains(text(),'Example 1')]")
    @Required
    @ElementTitle("Ссылка Example 1")
    public Link example1Link;

    @FindByXpath("//a[contains(text(),'Example 2')]")
    @Required
    @ElementTitle("Ссылка Example 2")
    public Link example2Link;

    @FindByXpath("//div[@id='start']/button")
    @ElementTitle("Кнопка Start")
    public Button startButton;

    @FindByXpath("//div[@id='finish']")
    @ElementTitle("Загруженный элемент")
    public Div finishElement;

    @Override
    protected String path() {
        return "/dynamic_loading";
    }

    

    @Step("Открываю пример 1 (скрытый элемент)")
    public DynamicLoadingPage openExample1() {
        navigateWithRetry(BASE_URL + "/dynamic_loading/1");
        return this;
    }

    @Step("Открываю пример 2 (элемент добавляется после загрузки)")
    public DynamicLoadingPage openExample2() {
        navigateWithRetry(BASE_URL + "/dynamic_loading/2");
        return this;
    }

    @Step("Нажимаю Start")
    public DynamicLoadingPage clickStart() {
        startButton.clickButton();
        return this;
    }

    @Step("Проверяю, что загруженный элемент отображается с текстом Hello World!")
    public DynamicLoadingPage assertLoaded() {
        finishElement.assertIsVisible(new LocatorAssertions.IsVisibleOptions()
                .setTimeout(TestConfigProvider.get().assertionTimeoutMs()));
        finishElement.assertContainsText("Hello World!");
        return this;
    }
}
