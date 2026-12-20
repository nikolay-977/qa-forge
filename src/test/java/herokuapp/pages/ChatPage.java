package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Button;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.element.Input;

@PageObject(name = "Chat")
public class ChatPage extends BasePage<ChatPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//input[@id='name']")
    @Required
    @ElementTitle("Поле Name")
    public Input nameInput;

    @FindByXpath("//button[@id='join']")
    @Required
    @ElementTitle("Кнопка Join")
    public Button joinButton;

    @FindByXpath("//input[@id='message']")
    @ElementTitle("Поле Message")
    public Input messageInput;

    @FindByXpath("//button[@id='send']")
    @ElementTitle("Кнопка Send")
    public Button sendButton;

    @FindByXpath("//ul[@id='messages']")
    @ElementTitle("Сообщения чата")
    public Div messages;

    @FindByXpath("//span[@id='status']")
    @Required
    @ElementTitle("Статус соединения")
    public Div status;

    @Override
    protected String path() {
        return "/chat";
    }

    

    @Step("Присоединяюсь к чату под именем '{0}'")
    public ChatPage join(String name) {
        page.waitForFunction("() => document.getElementById('status').textContent === 'Connected'");
        nameInput.fill(name);
        joinButton.clickButton();
        page.waitForCondition(() -> messageInput.getLocator().isEnabled());
        return this;
    }

    @Step("Отправляю сообщение '{0}'")
    public ChatPage sendMessage(String text) {
        messageInput.fill(text);
        sendButton.clickButton();
        return this;
    }

    @Step("Проверяю, что сообщение '{0}' появилось в чате")
    public ChatPage assertMessageShown(String text) {
        messages.assertContainsText(text);
        return this;
    }
}
