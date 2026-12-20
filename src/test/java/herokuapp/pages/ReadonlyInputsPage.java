package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.CheckBox;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.element.Input;

@PageObject(name = "Read-only Inputs")
public class ReadonlyInputsPage extends BasePage<ReadonlyInputsPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//input[@id='checkbox']")
    @Required
    @ElementTitle("Чекбокс переключения режима read-only")
    public CheckBox toggleCheckbox;

    @FindByXpath("//input[@id='textfield']")
    @Required
    @ElementTitle("Редактируемое текстовое поле")
    public Input textfield;

    @FindByXpath("//input[@id='always-readonly']")
    @Required
    @ElementTitle("Поле, всегда доступное только для чтения")
    public Input alwaysReadonlyInput;

    @FindByXpath("//input[@id='disabled']")
    @Required
    @ElementTitle("Отключённое поле")
    public Input disabledInput;

    @Override
    protected String path() {
        return "/readonly";
    }

    

    @Step("Ввожу значение '{0}' в редактируемое поле")
    public ReadonlyInputsPage typeIntoTextfield(String value) {
        textfield.fill(value);
        return this;
    }

    @Step("Проверяю, что в поле введено значение '{0}'")
    public ReadonlyInputsPage assertTextfieldValue(String expected) {
        textfield.assertHasValue(expected);
        return this;
    }

    @Step("Включаю режим read-only чекбоксом")
    public ReadonlyInputsPage checkToggle() {
        toggleCheckbox.check();
        return this;
    }

    @Step("Проверяю, что текстовое поле стало read-only")
    public ReadonlyInputsPage assertTextfieldReadonly() {
        textfield.assertHasAttribute("readonly", "");
        return this;
    }

    @Step("Проверяю, что поле always-readonly имеет атрибут readonly")
    public ReadonlyInputsPage assertAlwaysReadonly() {
        alwaysReadonlyInput.assertHasAttribute("readonly", "");
        return this;
    }

    @Step("Проверяю, что поле disabled отключено")
    public ReadonlyInputsPage assertDisabled() {
        disabledInput.assertIsDisabled();
        return this;
    }
}
