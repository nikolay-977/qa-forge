package ru.playwright.factory.element;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;

/**
 * Чекбокс. Наследник {@link UiElement}.
 */
@ElementTitle("Чекбокс")
public class CheckBox extends UiElement<CheckBox> {

    @Step("Пользователь отмечает чекбокс [{this.elementTitle}]")
    public CheckBox check() {
        super.check();
        return self();
    }

    @Step("Пользователь снимает отметку чекбокса [{this.elementTitle}]")
    public CheckBox uncheck() {
        super.uncheck();
        return self();
    }
}