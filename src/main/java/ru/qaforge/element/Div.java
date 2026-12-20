package ru.qaforge.element;
import ru.qaforge.annotation.ElementTitle;

/**
 * Блочный контейнер (&lt;div&gt;). Наследник {@link UiElement}.
 * Часто служит родителем для вложенных элементов через {@code parent}.
 */
@ElementTitle("Контейнер")
public class Div extends UiElement<Div> {

    /** Возвращает текст внутри контейнера. */
    public String getText() {
        return innerText();
    }
}