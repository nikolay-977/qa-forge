package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Button;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.element.Input;

@PageObject(name = "Native Dialog")
public class NativeDialogPage extends BasePage<NativeDialogPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//button[@id='open-modal']")
    @Required
    @ElementTitle("Кнопка Open modal dialog")
    public Button openModalButton;

    @FindByXpath("//dialog[@id='modal-dialog']")
    @ElementTitle("Модальный диалог")
    public Div modalDialog;

    @FindByXpath("//input[@id='modal-name']")
    @ElementTitle("Поле Your name")
    public Input modalNameInput;

    @FindByXpath("//button[@id='modal-confirm']")
    @ElementTitle("Кнопка Confirm")
    public Button confirmButton;

    @FindByXpath("//p[@id='result']")
    @ElementTitle("Результат работы диалога")
    public Div result;

    @Override
    protected String path() {
        return "/dialog";
    }

    

    @Step("Открываю модальный диалог")
    public NativeDialogPage openModal() {
        openModalButton.clickButton();
        return this;
    }

    @Step("Проверяю, что модальный диалог открыт")
    public NativeDialogPage assertModalVisible() {
        modalDialog.assertIsVisible();
        return this;
    }

    @Step("Ввожу имя в модальном диалоге: '{0}'")
    public NativeDialogPage typeName(String name) {
        modalNameInput.fill(name);
        return this;
    }

    @Step("Нажимаю Confirm в модальном диалоге")
    public NativeDialogPage confirm() {
        confirmButton.clickButton();
        return this;
    }

    @Step("Проверяю результат диалога содержит '{0}'")
    public NativeDialogPage assertResultContains(String expected) {
        result.assertContainsText(expected);
        return this;
    }
}
