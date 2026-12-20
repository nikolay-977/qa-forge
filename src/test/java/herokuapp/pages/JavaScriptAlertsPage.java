package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Button;
import ru.playwright.factory.element.Div;

@PageObject(name = "JavaScript Alerts")
public class JavaScriptAlertsPage extends BasePage<JavaScriptAlertsPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//button[@onclick='jsAlert()']")
    @Required
    @ElementTitle("Кнопка Click for JS Alert")
    public Button jsAlertButton;

    @FindByXpath("//button[@onclick='jsConfirm()']")
    @Required
    @ElementTitle("Кнопка Click for JS Confirm")
    public Button jsConfirmButton;

    @FindByXpath("//button[@onclick='jsPrompt()']")
    @Required
    @ElementTitle("Кнопка Click for JS Prompt")
    public Button jsPromptButton;

    @FindByXpath("//p[@id='result']")
    @ElementTitle("Результат выполнения alert/confirm/prompt")
    public Div result;

    @Override
    protected String path() {
        return "/javascript_alerts";
    }

    

    @Step("Нажимаю кнопку Click for JS Alert")
    public JavaScriptAlertsPage clickAlert() {
        jsAlertButton.clickButton();
        return this;
    }

    @Step("Нажимаю кнопку Click for JS Confirm")
    public JavaScriptAlertsPage clickConfirm() {
        jsConfirmButton.clickButton();
        return this;
    }

    @Step("Нажимаю кнопку Click for JS Prompt")
    public JavaScriptAlertsPage clickPrompt() {
        jsPromptButton.clickButton();
        return this;
    }

    @Step("Проверяю, что результат содержит '{0}'")
    public JavaScriptAlertsPage assertResultContains(String expected) {
        result.assertContainsText(expected);
        return this;
    }
}
