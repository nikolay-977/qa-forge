package ru.playwright.factory.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Локатор по атрибуту {@code data-testid} (метод Playwright {@code getByTestId}).
 *
 * <p>Пример:
 * <pre>{@code
 * @FindByTestId("submit-button")
 * public Locator submit;
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface FindByTestId {
    String value();

    /** Имя поля-{@code Locator} в том же Page Object, относительно которого резолвится локатор. */
    String parent() default "";
}