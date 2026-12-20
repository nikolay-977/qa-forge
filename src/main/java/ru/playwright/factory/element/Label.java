package ru.playwright.factory.element;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;

/**
 * Текстовая метка. Наследник {@link UiElement}.
 */
@ElementTitle("Текстовая метка")
public class Label extends UiElement<Label> {

    @Step("Пользователь проверяет текст [{this.elementTitle}]")
    public String getText() {
        return innerText();
    }

    @Step("Пользователь кликает на метку [{this.elementTitle}]")
    public Label clickLabel() {
        click();
        return self();
    }
}