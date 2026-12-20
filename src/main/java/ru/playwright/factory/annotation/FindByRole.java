package ru.playwright.factory.annotation;

import com.microsoft.playwright.options.AriaRole;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Локатор по ARIA-роли (метод Playwright {@code getByRole}).
 *
 * <p>Пример:
 * <pre>{@code
 * @FindByRole(role = AriaRole.BUTTON, name = "Submit")
 * public Locator submit;
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface FindByRole {
    AriaRole role();

    /** Ленивый вариант: роль как строка, см. {@link #role()}. */
    String name() default "";

    /** Имя поля-{@code Locator} в том же Page Object, относительно которого резолвится локатор. */
    String parent() default "";
}