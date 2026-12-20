package ru.playwright.factory.element;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;

import java.util.regex.Pattern;

/**
 * Контракт fluent-проверок с реализацией по умолчанию.
 *
 * <p>Реализация опирается на два абстрактных метода: {@link #getLocator()}
 * и {@link #getElementTitle()}. Наследники (в т.ч. {@link UiElement})
 * предоставляют их, а все {@code assert*} получают автоматически.
 *
 * <p>Возвращаемый тип — {@code T} (self-typed), что сохраняет fluent-цепочки
 * и конкретный тип наследника.
 */
public interface Assertable<T extends Assertable<T>> {

    /** Локатор, над которым выполняются проверки. */
    Locator getLocator();

    /** Человекочитаемое название элемента для Allure-шагов. */
    String getElementTitle();

    /** Возвращает {@code this} как {@code T}. */
    @SuppressWarnings("unchecked")
    default T self() {
        return (T) this;
    }

    // =====================================================================
    //  Базовые состояния
    // =====================================================================

    @Step("Проверка: элемент [{this.elementTitle}] прикреплён к DOM")
    default T assertIsAttached() {
        PlaywrightAssertions.assertThat(getLocator()).isAttached();
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] отмечен (checked)")
    default T assertIsChecked() {
        PlaywrightAssertions.assertThat(getLocator()).isChecked();
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] отмечен (checked), options={0}")
    default T assertIsChecked(LocatorAssertions.IsCheckedOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).isChecked(options);
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] недоступен (disabled)")
    default T assertIsDisabled() {
        PlaywrightAssertions.assertThat(getLocator()).isDisabled();
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] недоступен (disabled), options={0}")
    default T assertIsDisabled(LocatorAssertions.IsDisabledOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).isDisabled(options);
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] доступен для редактирования")
    default T assertIsEditable() {
        PlaywrightAssertions.assertThat(getLocator()).isEditable();
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] доступен для редактирования, options={0}")
    default T assertIsEditable(LocatorAssertions.IsEditableOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).isEditable(options);
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] пуст")
    default T assertIsEmpty() {
        PlaywrightAssertions.assertThat(getLocator()).isEmpty();
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] пуст, options={0}")
    default T assertIsEmpty(LocatorAssertions.IsEmptyOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).isEmpty(options);
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] доступен (enabled)")
    default T assertIsEnabled() {
        PlaywrightAssertions.assertThat(getLocator()).isEnabled();
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] доступен (enabled), options={0}")
    default T assertIsEnabled(LocatorAssertions.IsEnabledOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).isEnabled(options);
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] в фокусе")
    default T assertIsFocused() {
        PlaywrightAssertions.assertThat(getLocator()).isFocused();
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] в фокусе, options={0}")
    default T assertIsFocused(LocatorAssertions.IsFocusedOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).isFocused(options);
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] скрыт")
    default T assertIsHidden() {
        PlaywrightAssertions.assertThat(getLocator()).isHidden();
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] скрыт, options={0}")
    default T assertIsHidden(LocatorAssertions.IsHiddenOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).isHidden(options);
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] видим в области просмотра")
    default T assertIsInViewport() {
        PlaywrightAssertions.assertThat(getLocator()).isInViewport();
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] видим в области просмотра, options={0}")
    default T assertIsInViewport(LocatorAssertions.IsInViewportOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).isInViewport(options);
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] видим")
    default T assertIsVisible() {
        PlaywrightAssertions.assertThat(getLocator()).isVisible();
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] видим, options={0}")
    default T assertIsVisible(LocatorAssertions.IsVisibleOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).isVisible(options);
        return self();
    }

    // =====================================================================
    //  Текст
    // =====================================================================

    @Step("Проверка: [{this.elementTitle}] содержит текст '{0}'")
    default T assertContainsText(String expected) {
        PlaywrightAssertions.assertThat(getLocator()).containsText(expected);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] содержит текст '{0}', options={1}")
    default T assertContainsText(String expected, LocatorAssertions.ContainsTextOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).containsText(expected, options);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] содержит текст по шаблону '{0}'")
    default T assertContainsText(Pattern expected) {
        PlaywrightAssertions.assertThat(getLocator()).containsText(expected);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] содержит текст по шаблону '{0}', options={1}")
    default T assertContainsText(Pattern expected, LocatorAssertions.ContainsTextOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).containsText(expected, options);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] содержит ровно текст '{0}'")
    default T assertHasText(String expected) {
        PlaywrightAssertions.assertThat(getLocator()).hasText(expected);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] содержит ровно текст '{0}', options={1}")
    default T assertHasText(String expected, LocatorAssertions.HasTextOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).hasText(expected, options);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] содержит текст точно по шаблону '{0}'")
    default T assertHasText(Pattern expected) {
        PlaywrightAssertions.assertThat(getLocator()).hasText(expected);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] содержит текст точно по шаблону '{0}', options={1}")
    default T assertHasText(Pattern expected, LocatorAssertions.HasTextOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).hasText(expected, options);
        return self();
    }

    // =====================================================================
    //  Доступность
    // =====================================================================

    @Step("Проверка: [{this.elementTitle}] имеет описание '{0}'")
    default T assertHasAccessibleDescription(String expected) {
        PlaywrightAssertions.assertThat(getLocator()).hasAccessibleDescription(expected);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет описание '{0}', options={1}")
    default T assertHasAccessibleDescription(String expected,
                                             LocatorAssertions.HasAccessibleDescriptionOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).hasAccessibleDescription(expected, options);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет описание по шаблону '{0}'")
    default T assertHasAccessibleDescription(Pattern expected) {
        PlaywrightAssertions.assertThat(getLocator()).hasAccessibleDescription(expected);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет описание по шаблону '{0}', options={1}")
    default T assertHasAccessibleDescription(Pattern expected,
                                             LocatorAssertions.HasAccessibleDescriptionOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).hasAccessibleDescription(expected, options);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет доступное имя '{0}'")
    default T assertHasAccessibleName(String expected) {
        PlaywrightAssertions.assertThat(getLocator()).hasAccessibleName(expected);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет доступное имя '{0}', options={1}")
    default T assertHasAccessibleName(String expected,
                                      LocatorAssertions.HasAccessibleNameOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).hasAccessibleName(expected, options);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет доступное имя по шаблону '{0}'")
    default T assertHasAccessibleName(Pattern expected) {
        PlaywrightAssertions.assertThat(getLocator()).hasAccessibleName(expected);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет доступное имя по шаблону '{0}', options={1}")
    default T assertHasAccessibleName(Pattern expected,
                                      LocatorAssertions.HasAccessibleNameOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).hasAccessibleName(expected, options);
        return self();
    }

    // =====================================================================
    //  Атрибуты / свойства
    // =====================================================================

    @Step("Проверка: [{this.elementTitle}] имеет атрибут '{0}' равный '{1}'")
    default T assertHasAttribute(String name, String value) {
        PlaywrightAssertions.assertThat(getLocator()).hasAttribute(name, value);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет атрибут '{0}' равный '{1}', options={2}")
    default T assertHasAttribute(String name, String value,
                                 LocatorAssertions.HasAttributeOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).hasAttribute(name, value, options);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет класс '{0}'")
    default T assertHasClass(String expected) {
        PlaywrightAssertions.assertThat(getLocator()).hasClass(expected);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет класс '{0}', options={1}")
    default T assertHasClass(String expected, LocatorAssertions.HasClassOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).hasClass(expected, options);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет CSS-свойство '{0}' равное '{1}'")
    default T assertHasCSS(String name, String value) {
        PlaywrightAssertions.assertThat(getLocator()).hasCSS(name, value);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет CSS-свойство '{0}' равное '{1}', options={2}")
    default T assertHasCSS(String name, String value, LocatorAssertions.HasCSSOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).hasCSS(name, value, options);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет id '{0}'")
    default T assertHasId(String id) {
        PlaywrightAssertions.assertThat(getLocator()).hasId(id);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет id '{0}', options={1}")
    default T assertHasId(String id, LocatorAssertions.HasIdOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).hasId(id, options);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет JS-свойство '{0}' равное '{1}'")
    default T assertHasJSProperty(String name, Object value) {
        PlaywrightAssertions.assertThat(getLocator()).hasJSProperty(name, value);
        return self();
    }

    // =====================================================================
    //  Количество / роль / значение
    // =====================================================================

    @Step("Проверка: [{this.elementTitle}] содержит ровно {0} элементов")
    default T assertHasCount(int count) {
        PlaywrightAssertions.assertThat(getLocator()).hasCount(count);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] содержит ровно {0} элементов, options={1}")
    default T assertHasCount(int count, LocatorAssertions.HasCountOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).hasCount(count, options);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет ARIA-роль '{0}'")
    default T assertHasRole(AriaRole role) {
        PlaywrightAssertions.assertThat(getLocator()).hasRole(role);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет ARIA-роль '{0}', options={1}")
    default T assertHasRole(AriaRole role, LocatorAssertions.HasRoleOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).hasRole(role, options);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет значение '{0}'")
    default T assertHasValue(String expected) {
        PlaywrightAssertions.assertThat(getLocator()).hasValue(expected);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет значение '{0}', options={1}")
    default T assertHasValue(String expected, LocatorAssertions.HasValueOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).hasValue(expected, options);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет значение по шаблону '{0}'")
    default T assertHasValue(Pattern expected) {
        PlaywrightAssertions.assertThat(getLocator()).hasValue(expected);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] имеет значение по шаблону '{0}', options={1}")
    default T assertHasValue(Pattern expected, LocatorAssertions.HasValueOptions options) {
        PlaywrightAssertions.assertThat(getLocator()).hasValue(expected, options);
        return self();
    }

    // =====================================================================
    //  Отрицательные проверки (через PlaywrightAssertions.not())
    // =====================================================================

    @Step("Проверка: элемент [{this.elementTitle}] НЕ прикреплён к DOM")
    default T assertIsNotAttached() {
        PlaywrightAssertions.assertThat(getLocator()).not().isAttached();
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] НЕ отмечен (not checked)")
    default T assertIsNotChecked() {
        PlaywrightAssertions.assertThat(getLocator()).not().isChecked();
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] НЕ видим")
    default T assertIsNotVisible() {
        PlaywrightAssertions.assertThat(getLocator()).not().isVisible();
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] НЕ доступен (not enabled)")
    default T assertIsNotEnabled() {
        PlaywrightAssertions.assertThat(getLocator()).not().isEnabled();
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] НЕ доступен для редактирования")
    default T assertIsNotEditable() {
        PlaywrightAssertions.assertThat(getLocator()).not().isEditable();
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] НЕ пуст")
    default T assertIsNotEmpty() {
        PlaywrightAssertions.assertThat(getLocator()).not().isEmpty();
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] НЕ в фокусе")
    default T assertIsNotFocused() {
        PlaywrightAssertions.assertThat(getLocator()).not().isFocused();
        return self();
    }

    @Step("Проверка: элемент [{this.elementTitle}] НЕ видим в области просмотра")
    default T assertIsNotInViewport() {
        PlaywrightAssertions.assertThat(getLocator()).not().isInViewport();
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] НЕ содержит текст '{0}'")
    default T assertNotContainsText(String expected) {
        PlaywrightAssertions.assertThat(getLocator()).not().containsText(expected);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] НЕ содержит текст по шаблону '{0}'")
    default T assertNotContainsText(Pattern expected) {
        PlaywrightAssertions.assertThat(getLocator()).not().containsText(expected);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] НЕ содержит ровно текст '{0}'")
    default T assertNotHasText(String expected) {
        PlaywrightAssertions.assertThat(getLocator()).not().hasText(expected);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] НЕ содержит текст точно по шаблону '{0}'")
    default T assertNotHasText(Pattern expected) {
        PlaywrightAssertions.assertThat(getLocator()).not().hasText(expected);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] НЕ имеет значение '{0}'")
    default T assertNotHasValue(String expected) {
        PlaywrightAssertions.assertThat(getLocator()).not().hasValue(expected);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] НЕ имеет значение по шаблону '{0}'")
    default T assertNotHasValue(Pattern expected) {
        PlaywrightAssertions.assertThat(getLocator()).not().hasValue(expected);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] НЕ имеет атрибут '{0}' равный '{1}'")
    default T assertNotHasAttribute(String name, String value) {
        PlaywrightAssertions.assertThat(getLocator()).not().hasAttribute(name, value);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] НЕ имеет класс '{0}'")
    default T assertNotHasClass(String expected) {
        PlaywrightAssertions.assertThat(getLocator()).not().hasClass(expected);
        return self();
    }

    @Step("Проверка: [{this.elementTitle}] НЕ содержит ровно {0} элементов")
    default T assertNotHasCount(int count) {
        PlaywrightAssertions.assertThat(getLocator()).not().hasCount(count);
        return self();
    }
}