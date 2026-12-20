package ru.playwright.factory.element;

import com.microsoft.playwright.options.SelectOption;
import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;

/**
 * Выпадающий список (&lt;select&gt;). Наследник {@link UiElement}.
 */
@ElementTitle("Выпадающий список")
public class Select extends UiElement<Select> {

    @Step("Пользователь выбирает в [{this.elementTitle}] значение '{0}'")
    public Select selectByValue(String value) {
        selectOption(value);
        return self();
    }

    @Step("Пользователь выбирает в [{this.elementTitle}] опцию '{0}'")
    public Select selectByLabelText(String label) {
        selectOption(new SelectOption().setLabel(label));
        return self();
    }
}