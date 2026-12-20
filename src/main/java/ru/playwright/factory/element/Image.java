package ru.playwright.factory.element;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;

/**
 * Изображение. Наследник {@link UiElement}.
 */
@ElementTitle("Изображение")
public class Image extends UiElement<Image> {

    /** Возвращает src изображения. */
    public String getSrc() {
        return getAttribute("src");
    }

    /** Возвращает alt-текст изображения. */
    public String getAlt() {
        return getAttribute("alt");
    }

    @Step("Пользователь проверяет видимость изображения [{this.elementTitle}]")
    public Image assertImageVisible() {
        assertIsVisible();
        return self();
    }
}