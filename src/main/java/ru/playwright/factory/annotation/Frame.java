package ru.playwright.factory.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Помечает поле-fрейм (типа {@code FrameLocator} или наследника {@link UiFrame}).
 * Фабрика создаёт {@code FrameLocator} по CSS-селектору iframe.
 *
 * <p>Локаторы внутри фрейма указывают это поле как {@code parent} в {@code @FindBy*}:
 * <pre>{@code
 * @Frame("#payment-iframe")
 * public UiFrame paymentFrame;
 *
 * @FindByXpath("//input[@id='card-number']", parent = "paymentFrame")
 * public Locator cardNumber;
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Frame {
    /** CSS-селектор iframe. */
    String value();

    /** Человекочитаемое название фрейма. */
    String name() default "";
}