package ru.playwright.factory.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Локатор по placeholder (метод Playwright {@code getByPlaceholder}).
 *
 * <p>Пример:
 * <pre>{@code
 * @FindByPlaceholder("Search...")
 * public Locator searchBox;
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface FindByPlaceholder {
    String value();

    /** Имя поля-{@code Locator} в том же Page Object, относительно которого резолвится локатор. */
    String parent() default "";
}