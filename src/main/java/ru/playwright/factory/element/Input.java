package ru.playwright.factory.element;

import io.qameta.allure.Param;
import io.qameta.allure.Step;
import io.qameta.allure.model.Parameter;
import ru.playwright.factory.annotation.ElementTitle;

import static io.qameta.allure.model.Parameter.Mode.MASKED;

/**
 * Текстовое поле ввода. Наследник {@link UiElement}.
 */
@ElementTitle("Поле ввода")
public class Input extends UiElement<Input> {

    @Step("Пользователь вводит '{0}' в [{this.elementTitle}]")
    public Input fillSequentially(String text) {
        super.pressSequentially(text);
        return self();
    }

    @Step("Пользователь вводит секрет в [{this.elementTitle}]")
    public Input fillSequentiallyMasked(@Param(mode = MASKED) String text) {
        super.pressSequentiallyMasked(text);
        return self();
    }

    @Step("Пользователь заполняет значение '{0}' в [{this.elementTitle}]")
    public Input fill(String value) {
        super.fill(value);
        return self();
    }

    @Step("Пользователь заполняет значение '{0}' в [{this.elementTitle}]")
    public Input fillMasked(@Param(mode = MASKED)String value) {
        super.fillMasked(value);
        return self();
    }

    @Step("Пользователь нажимает клавишу '{0}' в [{this.elementTitle}]")
    public Input pressKey(String key) {
        press(key);
        return self();
    }
}