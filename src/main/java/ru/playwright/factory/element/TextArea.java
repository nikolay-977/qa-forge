package ru.playwright.factory.element;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;

/**
 * Многострочное текстовое поле. Наследник {@link UiElement}.
 */
@ElementTitle("Текстовое поле")
public class TextArea extends UiElement<TextArea> {

    @Step("Пользователь вводит '{0}' в [{this.elementTitle}]")
    public TextArea fillSequentially(String text) {
        pressSequentially(text);
        return self();
    }

    @Step("Пользователь заполняет [{this.elementTitle}] текстом '{0}'")
    public TextArea setText(String text) {
        fill(text);
        return self();
    }

    /** Возвращает введённый текст. */
    public String getValue() {
        return inputValue();
    }
}