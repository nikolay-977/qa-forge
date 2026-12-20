package ru.playwright.factory.element;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;

/**
 * Радиокнопка. Наследник {@link UiElement}.
 */
@ElementTitle("Радиокнопка")
public class RadioButton extends UiElement<RadioButton> {

    @Step("Пользователь выбирает радиокнопку [{this.elementTitle}]")
    public RadioButton select() {
        check();
        return self();
    }

    /** {@code true}, если радиокнопка выбрана. */
    public boolean isSelected() {
        return isChecked();
    }
}