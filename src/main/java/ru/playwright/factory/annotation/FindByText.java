package ru.playwright.factory.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Локатор по тексту (метод Playwright {@code getByText}).
 *
 * <p>Пример:
 * <pre>{@code
 * @FindByText("Welcome back")
 * public Locator welcomeMessage;
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface FindByText {
    String value();

    /** Имя поля-{@code Locator} в том же Page Object, относительно которого резолвится локатор. */
    String parent() default "";
}