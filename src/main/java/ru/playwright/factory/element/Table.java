package ru.playwright.factory.element;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;

import java.util.List;

/**
 * Таблица (&lt;table&gt;). Наследник {@link UiElement}.
 */
@ElementTitle("Таблица")
public class Table extends UiElement<Table> {

    protected String rowSelector;
    protected String tdSelector;

    protected UiElement row;

    @Override
    protected void init() {
        rowSelector = "body > tr";
        tdSelector = "td";
        row = new UiElement(locator.locator(rowSelector), "Строка");
    }

    /**
     * Возвращает строку таблицы (body).
     */
    public UiElement getRow(int indexRow) {
        return new UiElement(row.nth(indexRow).locator, "Строка[%d]".formatted(indexRow));
    }

    /**
     * Возвращает количество строк таблицы (body).
     */
    public int getRowCount() {
        return row.count();
    }

    /**
     * Возвращает текст всех строк таблицы.
     */
    public List<String> getRowTexts() {
        return row.allInnerTexts();
    }

    /**
     * Возвращает ячейку (строка, столбец, 0-based).
     */
    public UiElement getCell(int indexRow, int indexCol) {
        return new UiElement(getRow(indexRow).getLocator().locator(tdSelector).nth(indexCol), "Ячейка[%d:%d]".formatted(indexRow, indexCol));
    }

    /**
     * Возвращает текст ячейки (строка, столбец, 0-based).
     */
    public String getCellText(int row, int col) {
        return getCell(row, col).innerText();
    }

    @Step("Пользователь проверяет, что [{this.elementTitle}] содержит {0} строк")
    public Table assertRowCount(int expected) {
        row.assertHasCount(expected);
        return self();
    }
}