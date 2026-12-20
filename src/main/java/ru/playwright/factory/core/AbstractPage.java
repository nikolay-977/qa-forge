package ru.playwright.factory.core;
import ru.playwright.factory.annotation.PageObject;

import com.microsoft.playwright.Frame;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.playwright.factory.annotation.Required;
import ru.playwright.factory.element.Assertable;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.regex.Pattern;

/**
 * Базовый класс всех Page Object.
 *
 * <p>Поля:
 * <ul>
 *   <li>{@code page} — Playwright {@link Page} (инжектируется фабрикой);</li>
 *   <li>{@code name} — уникальное человекочитаемое имя страницы из аннотации
 *       {@link PageObject#name()}.</li>
 * </ul>
 *
 * <p>Методы-действия обёрнуты в fluent-версии с аннотацией {@link Step},
 * в описании используется плейсхолдер {@code '{this.name}'} (имя страницы). Fluent-методы
 * возвращают {@code this} (тип наследника), что позволяет строить цепочки:
 * {@code page.open("url").click("#btn");}.
 *
 * <p>От этого класса наследуются все страницы ({@code @PageObject}).
 */
public abstract class AbstractPage {

    private static final Logger log = LoggerFactory.getLogger(AbstractPage.class);

    protected Page page;
    protected String name;

    protected AbstractPage() {
        // Инжектируется фабрикой (PageObjectFactory).
    }

    public Page getPage() {
        return page;
    }

    public String getName() {
        return name;
    }

    @SuppressWarnings("unchecked")
    protected <T extends AbstractPage> T self() {
        return (T) this;
    }

    // ---------------------------------------------------------------------
    //  Проверка открытия/закрытия страницы по полям с @Required
    // ---------------------------------------------------------------------

    @Step("Проверяю, что страница '{this.name}' открыта")
    public AbstractPage assertOpened() {
        log.debug("Проверяю, что страница '{}' открыта", name);
        checkRequiredElements(true);
        return this;
    }

    @Step("Проверяю, что страница '{this.name}' закрыта")
    public AbstractPage assertClosed() {
        log.debug("Проверяю, что страница '{}' закрыта", name);
        checkRequiredElements(false);
        return this;
    }

    private void checkRequiredElements(boolean visible) {
        Set<String> checked = new HashSet<>();
        for (Class<?> current = getClass(); current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (!field.isAnnotationPresent(Required.class)) {
                    continue;
                }
                if (!checked.add(field.getName())) {
                    continue;
                }
                Locator locator = requiredLocator(field);
                log.debug("Проверяю обязательный элемент '{}' на странице '{}' (visible={})",
                        field.getName(), name, visible);
                if (visible) {
                    PlaywrightAssertions.assertThat(locator).isVisible();
                } else {
                    PlaywrightAssertions.assertThat(locator).isHidden();
                }
            }
        }
    }

    private Locator requiredLocator(Field field) {
        try {
            field.setAccessible(true);
            Object value = field.get(this);
            if (value == null) {
                throw new IllegalStateException(
                        "@Required поле '" + field.getName() + "' в " + getClass().getSimpleName()
                                + " не инициализировано (null)");
            }
            if (value instanceof Locator locator) {
                return locator;
            }
            if (value instanceof Assertable<?> element) {
                return element.getLocator();
            }
            throw new IllegalStateException(
                    "@Required поле '" + field.getName() + "' в " + getClass().getSimpleName()
                            + " должно быть Locator или UiElement/Assertable, но имеет тип "
                            + value.getClass().getName());
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Не удалось получить доступ к полю '" + field.getName() + "'", e);
        }
    }

    // ---------------------------------------------------------------------
    //  Навигация и перезагрузка (fluent)
    // ---------------------------------------------------------------------

    @Step("Открываю '{this.name}' по адресу '{0}'")
    public <T extends AbstractPage> T open(String url) {
        log.debug("Открываю страницу '{}' по адресу '{}'", name, url);
        page.navigate(url);
        return self();
    }

    @Step("Перезагружаю страницу '{this.name}'")
    public <T extends AbstractPage> T reload() {
        log.debug("Перезагружаю страницу '{}'", name);
        page.reload();
        return self();
    }

    @Step("Переходим назад на странице '{this.name}'")
    public <T extends AbstractPage> T goBack() {
        page.goBack();
        return self();
    }

    @Step("Переходим вперёд на странице '{this.name}'")
    public <T extends AbstractPage> T goForward() {
        page.goForward();
        return self();
    }

    // ---------------------------------------------------------------------
    //  Действия выборки/кликов (fluent)
    // ---------------------------------------------------------------------

    @Step("На '{this.name}' кликаю по '{0}'")
    public <T extends AbstractPage> T click(String selector) {
        log.debug("Кликаю по '{}' на странице '{}'", selector, name);
        page.click(selector);
        return self();
    }

    @Step("На '{this.name}' выполняю двойной клик по '{0}'")
    public <T extends AbstractPage> T dblclick(String selector) {
        page.dblclick(selector);
        return self();
    }

    @Step("На '{this.name}' заполняю '{0}' значением '{1}'")
    public <T extends AbstractPage> T fill(String selector, String value) {
        log.debug("Заполняю поле '{}' на странице '{}'", selector, name);
        page.fill(selector, value);
        return self();
    }

    @Step("На '{this.name}' фокусируюсь на '{0}'")
    public <T extends AbstractPage> T focus(String selector) {
        page.focus(selector);
        return self();
    }

    @Step("На '{this.name}' навожу курсор на '{0}'")
    public <T extends AbstractPage> T hover(String selector) {
        page.hover(selector);
        return self();
    }

    @Step("На '{this.name}' нажимаю клавишу '{1}' на '{0}'")
    public <T extends AbstractPage> T press(String selector, String key) {
        page.press(selector, key);
        return self();
    }

    @Step("На '{this.name}' отмечаю чекбокс '{0}'")
    public <T extends AbstractPage> T check(String selector) {
        page.check(selector);
        return self();
    }

    @Step("На '{this.name}' снимаю отметку чекбокса '{0}'")
    public <T extends AbstractPage> T uncheck(String selector) {
        page.uncheck(selector);
        return self();
    }

    @Step("На '{this.name}' задаю состояние чекбокса '{0}' = {1}")
    public <T extends AbstractPage> T setChecked(String selector, boolean checked) {
        page.setChecked(selector, checked);
        return self();
    }

    @Step("На '{this.name}' выполняю tap по '{0}'")
    public <T extends AbstractPage> T tap(String selector) {
        page.tap(selector);
        return self();
    }

    @Step("На '{this.name}' ввожу текст '{1}' в '{0}'")
    public <T extends AbstractPage> T type(String selector, String text) {
        page.type(selector, text);
        return self();
    }

    @Step("На '{this.name}' загружаю файл в '{0}'")
    public <T extends AbstractPage> T setInputFiles(String selector, Path... files) {
        page.setInputFiles(selector, files);
        return self();
    }

    // ---------------------------------------------------------------------
    //  Ожидания (fluent)
    // ---------------------------------------------------------------------

    @Step("На '{this.name}' ожидаю загрузку состояния")
    public <T extends AbstractPage> T waitForLoadState() {
        page.waitForLoadState();
        return self();
    }

    @Step("На '{this.name}' ожидаю выполнения условия")
    public <T extends AbstractPage> T waitForCondition(BooleanSupplier condition) {
        page.waitForCondition(condition);
        return self();
    }

    @Step("На '{this.name}' ожидаю URL '{0}'")
    public <T extends AbstractPage> T waitForURL(String url) {
        page.waitForURL(url);
        return self();
    }

    @Step("На '{this.name}' ожидаю URL по шаблону '{0}'")
    public <T extends AbstractPage> T waitForURL(Pattern pattern) {
        page.waitForURL(pattern);
        return self();
    }

    @Step("На '{this.name}' перехватываю ответ {0}-запроса по URL-шаблону '{1}'")
    public Response interceptResponse(String method, String urlPattern, Runnable action) {
        return page.waitForResponse(
                response -> response.request().method().equals(method)
                        && response.url().contains(urlPattern),
                action);
    }

    // ---------------------------------------------------------------------
    //  Методы, возвращающие значения (не fluent)
    // ---------------------------------------------------------------------

    public String title() {
        return page.title();
    }

    public String content() {
        return page.content();
    }

    public String url() {
        return page.url();
    }

    public Locator locator(String selector) {
        return page.locator(selector);
    }

    public Response navigate(String url) {
        return page.navigate(url);
    }

    public byte[] screenshot() {
        return page.screenshot();
    }

    public Locator getByText(String text) {
        return page.getByText(text);
    }

    public Locator getByTestId(String testId) {
        return page.getByTestId(testId);
    }

    public List<Frame> frames() {
        return page.frames();
    }

    public boolean isClosed() {
        return page.isClosed();
    }

    public void close() {
        page.close();
    }

    // ---------------------------------------------------------------------
    //  Утилиты
    // ---------------------------------------------------------------------

    @Step("Логирую на '{this.name}': {0}")
    public <T extends AbstractPage> T logStep(String message) {
        log.debug("{}", message);
        return self();
    }
}