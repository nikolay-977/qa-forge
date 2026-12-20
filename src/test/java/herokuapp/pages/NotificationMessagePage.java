package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.element.Link;

import java.util.regex.Pattern;

@PageObject(name = "Notification Messages")
public class NotificationMessagePage extends BasePage<NotificationMessagePage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//div[@class='example']//a[contains(@href, '/notification_message')]")
    @Required
    @ElementTitle("Ссылка загрузки нового сообщения")
    public Link loadNewMessageLink;

    @FindByXpath("//*[@id='flash']")
    @ElementTitle("Уведомление")
    public Div flashMessage;

    @Override
    protected String path() {
        return "/notification_message";
    }

    

    @Step("Загружаю новое уведомление")
    public NotificationMessagePage loadNewMessage() {
        loadNewMessageLink.click();
        return this;
    }

    @Step("Проверяю, что уведомление отображается")
    public NotificationMessagePage assertFlashVisible() {
        flashMessage.assertIsVisible();
        flashMessage.assertContainsText(Pattern.compile("Action (successful|unsuccesful).*"));
        return this;
    }
}
