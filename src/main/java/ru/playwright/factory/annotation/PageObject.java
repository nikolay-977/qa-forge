package ru.playwright.factory.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Маркирует класс как Page Object. Фабрика использует эту аннотацию, чтобы
 * инжектировать Playwright {@code Page} в поле {@code page}, а также заполнить
 * уникальное человекочитаемое имя страницы {@code name}.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface PageObject {
    /** Уникальное человекочитаемое имя страницы (значение поля {@code name}). */
    String name();
}