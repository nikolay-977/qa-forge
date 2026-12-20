package ru.playwright.factory.element;

import ru.playwright.factory.annotation.ElementTitle;

/**
 * Элемент списка (&lt;li&gt;). Наследник {@link UiElement}.
 */
@ElementTitle("Элемент списка")
public class Item extends UiElement<Item> {

    /** Возвращает текст элемента списка. */
    public String getText() {
        return innerText();
    }
}