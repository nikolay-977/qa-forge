package herokuapp.pages;

import ru.qaforge.annotation.Required;

import io.qameta.allure.Step;
import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByXpath;
import ru.qaforge.annotation.PageObject;
import ru.qaforge.element.Button;
import ru.qaforge.element.CheckBox;
import ru.qaforge.element.Div;
import ru.qaforge.element.Input;

@PageObject(name = "Dynamic Controls")
public class DynamicControlsPage extends BasePage<DynamicControlsPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//form[@id='checkbox-example']//input[@type='checkbox']")
    @Required
    @ElementTitle("Чекбокс")
    public CheckBox checkbox;

    @FindByXpath("//form[@id='checkbox-example']/button")
    @Required
    @ElementTitle("Кнопка удаления/добавления чекбокса")
    public Button checkboxButton;

    @FindByXpath("//form[@id='input-example']/input")
    @Required
    @ElementTitle("Поле ввода")
    public Input textInput;

    @FindByXpath("//form[@id='input-example']/button")
    @Required
    @ElementTitle("Кнопка включения/выключения поля")
    public Button inputButton;

    @Override
    protected String path() {
        return "/dynamic_controls";
    }

    

    @Step("Нажимаю кнопку Remove/Add у чекбокса")
    public DynamicControlsPage clickCheckboxButton() {
        checkboxButton.clickButton();
        return this;
    }

    @Step("Проверяю, что чекбокс скрыт")
    public DynamicControlsPage assertCheckboxHidden() {
        checkbox.assertIsHidden();
        return this;
    }

    @Step("Проверяю, что чекбокс отображается")
    public DynamicControlsPage assertCheckboxVisible() {
        checkbox.assertIsVisible();
        return this;
    }

    @Step("Нажимаю кнопку Enable/Disable")
    public DynamicControlsPage clickInputButton() {
        inputButton.clickButton();
        return this;
    }

    @Step("Проверяю, что поле ввода включено")
    public DynamicControlsPage assertInputEnabled() {
        textInput.assertIsEnabled();
        return this;
    }

    @Step("Проверяю, что поле ввода выключено")
    public DynamicControlsPage assertInputDisabled() {
        textInput.assertIsDisabled();
        return this;
    }
}
