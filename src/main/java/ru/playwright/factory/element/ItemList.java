package ru.playwright.factory.element;

import ru.playwright.factory.annotation.ElementTitle;

import java.util.List;

/**
 * Список (&lt;ul&gt;/&lt;ol&gt;). Наследник {@link UiElement}.
 * Позволяет получать элементы списка как {@link Item}.
 */
@ElementTitle("Список")
public class ItemList extends UiElement<ItemList> {

    protected String liSelector;
    protected UiElement item;

    @Override
    protected void init() {
        liSelector = "> li";
        item = new UiElement(locator.locator(liSelector), "Элемент списка");
    }

    /** Возвращает текст всех элементов списка. */
    public List<String> getItemTexts() {
        return item.allInnerTexts();
    }

    /** Возвращает количество элементов списка. */
    public int getItemCount() {
        return item.count();
    }

    /** Возвращает тексты всех элементов как единый список (проверочный). */
    public ItemList assertItemCount(int expected) {
        item.assertHasCount(expected);
        return self();
    }
}