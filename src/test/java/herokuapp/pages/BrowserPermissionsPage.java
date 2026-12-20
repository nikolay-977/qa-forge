package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Button;
import ru.playwright.factory.element.Div;

@PageObject(name = "Browser Permissions")
public class BrowserPermissionsPage extends BasePage<BrowserPermissionsPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//td[@id='state-notifications']")
    @Required
    @ElementTitle("Состояние разрешения notifications")
    public Div notificationsState;

    @FindByXpath("//td[@id='state-clipboard-read']")
    @Required
    @ElementTitle("Состояние разрешения clipboard-read")
    public Div clipboardReadState;

    @FindByXpath("//input[@id='clipboard-text']")
    @ElementTitle("Текст для копирования")
    public Div clipboardText;

    @FindByXpath("//button[@id='copy']")
    @Required
    @ElementTitle("Кнопка Copy")
    public Button copyButton;

    @FindByXpath("//button[@id='paste']")
    @Required
    @ElementTitle("Кнопка Paste")
    public Button pasteButton;

    @FindByXpath("//p[@id='clipboard-result']")
    @ElementTitle("Результат работы с буфером обмена")
    public Div clipboardResult;

    @Override
    protected String path() {
        return "/permissions";
    }

    

    @Step("Проверяю, что состояния разрешений notifications='{0}' и clipboard-read='{1}'")
    public BrowserPermissionsPage assertStates(String notifications, String clipboardRead) {
        notificationsState.assertHasText(notifications);
        clipboardReadState.assertHasText(clipboardRead);
        return this;
    }

    @Step("Копирую текст в буфер обмена")
    public BrowserPermissionsPage copy() {
        copyButton.clickButton();
        return this;
    }

    @Step("Вставляю текст из буфера обмена")
    public BrowserPermissionsPage paste() {
        pasteButton.clickButton();
        return this;
    }

    @Step("Проверяю, что результат работы с буфером содержит '{0}'")
    public BrowserPermissionsPage assertClipboardResult(String expected) {
        clipboardResult.assertContainsText(expected);
        return this;
    }
}
