package ru.playwright.factory.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Локатор по XPath-выражению.
 *
 * <p>Пример:
 * <pre>{@code
 * @FindByXpath("//div[@class='carousel']//button[@aria-label='Next']")
 * public Locator nextButton;
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface FindByXpath {
    String value();

    /** Имя поля-{@code Locator} в том же Page Object, относительно которого резолвится локатор. */
    String parent() default "";
}