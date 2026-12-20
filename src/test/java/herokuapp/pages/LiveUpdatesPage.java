package herokuapp.pages;

import ru.qaforge.annotation.Required;

import io.qameta.allure.Step;
import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByXpath;
import ru.qaforge.annotation.PageObject;
import ru.qaforge.element.Button;
import ru.qaforge.element.Div;

@PageObject(name = "Live Updates")
public class LiveUpdatesPage extends BasePage<LiveUpdatesPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//button[@id='start']")
    @Required
    @ElementTitle("Кнопка Start updates")
    public Button startButton;

    @FindByXpath("//ul[@id='updates']/li")
    @ElementTitle("Полученное обновление")
    public Div updates;

    @FindByXpath("//p[@id='connection']")
    @ElementTitle("Статус соединения")
    public Div connection;

    @Override
    protected String path() {
        return "/live_updates";
    }

    

    @Step("Запускаю получение обновлений")
    public LiveUpdatesPage clickStart() {
        startButton.clickButton();
        return this;
    }

    @Step("Проверяю, что получено хотя бы одно обновление")
    public LiveUpdatesPage assertUpdateReceived() {
        updates.first().assertIsVisible();
        return this;
    }
}
