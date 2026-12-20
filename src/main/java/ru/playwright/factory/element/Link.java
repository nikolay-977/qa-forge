package ru.playwright.factory.element;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.KeyboardModifier;
import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;

import java.util.List;

/**
 * Ссылка. Наследник {@link UiElement}.
 */
@ElementTitle("Ссылка")
public class Link extends UiElement<Link> {

    @Step("Пользователь переходит по ссылке [{this.elementTitle}]")
    public Link clickLink() {
        click();
        return self();
    }

    @Step("Пользователь открывает ссылку [{this.elementTitle}] в новой вкладке")
    public Link clickInNewTab() {
        locator.click(new Locator.ClickOptions().setModifiers(
                List.of(KeyboardModifier.CONTROL)));
        return self();
    }

    /** Возвращает href ссылки. */
    public String getHref() {
        return getAttribute("href");
    }
}