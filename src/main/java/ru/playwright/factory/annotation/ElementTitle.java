package ru.playwright.factory.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Задаёт человекочитаемое название элемента.
 *
 * <p>Аннотация может стоять:
 * <ul>
 *   <li>на поле-источнике локатора (типа {@code Locator} или наследнике {@link UiElement}) —
 *       задаёт {@code elementTitle} возвращаемого элемента/страницы; читается фабрикой.</li>
 *   <li>на классе-наследнике {@link UiElement} — задаёт {@code elementTitle} по умолчанию
 *       для этого типа элемента.</li>
 * </ul>
 *
 * <p>Пример:
 * <pre>{@code
 * @FindByXpath("//input[@id='username']")
 * @ElementTitle("Поле ввода логина")
 * public UiElement username;
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.TYPE})
public @interface ElementTitle {
    String value();
}