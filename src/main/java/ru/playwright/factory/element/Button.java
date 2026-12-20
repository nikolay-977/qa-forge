package ru.playwright.factory.element;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;

/**
 * Кнопка. Наследник {@link UiElement}.
 */
@ElementTitle("Кнопка")
public class Button extends UiElement<Button> {

    @Step("Пользователь нажимает [{this.elementTitle}]")
    public Button clickButton() {
        click();
        return self();
    }

    @Step("Пользователь дважды нажимает [{this.elementTitle}]")
    public Button doubleClick() {
        dblclick();
        return self();
    }
}