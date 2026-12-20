package ru.playwright.factory.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Маркирует обязательный элемент Page Object.
 *
 * <p>Методы {@code AbstractPage.assertOpened()} и {@code AbstractPage.assertClosed()}
 * через рефлексию находят поля с этой аннотацией и проверяют:
 * <ul>
 *   <li>{@code assertOpened()} — элемент видим;</li>
 *   <li>{@code assertClosed()} — элемент невидим.</li>
 * </ul>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Required {
}
