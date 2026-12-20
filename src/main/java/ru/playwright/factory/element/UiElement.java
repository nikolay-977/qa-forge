package ru.playwright.factory.element;

import com.microsoft.playwright.ElementHandle;
import com.microsoft.playwright.FrameLocator;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.FilePayload;
import com.microsoft.playwright.options.SelectOption;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.List;

import static io.qameta.allure.model.Parameter.Mode.MASKED;

/**
 * Обёртка над {@link Locator}. Проверки — в {@link Assertable}.
 */
public class UiElement<T extends UiElement<T>> implements Assertable<T> {

    private static final Logger log = LoggerFactory.getLogger(UiElement.class);

    protected Locator locator;
    protected String elementTitle;

    protected UiElement() {
    }

    public UiElement(Locator locator, String elementTitle) {
        this.locator = locator;
        this.elementTitle = this.getClass().getSimpleName() + ":" + elementTitle;
        init();
    }

    protected void init() {
    }

    public static <E extends UiElement<E>> E wrap(E element, Locator locator, String elementTitle) {
        element.locator = locator;
        element.elementTitle = element.getClass().getSimpleName() + ":" + elementTitle;
        element.init();
        return element;
    }

    @Override
    public Locator getLocator() {
        return locator;
    }

    @Deprecated
    protected void setLocator(Locator locator) {
        this.locator = locator;
    }

    @Override
    public String getElementTitle() {
        return elementTitle;
    }

    public void setElementTitle(String elementTitle) {
        this.elementTitle = elementTitle;
    }

    // =====================================================================
    //  Делегирование методов Locator (без options)
    // =====================================================================

    public List<String> allInnerTexts() { return locator.allInnerTexts(); }
    public List<String> allTextContents() { return locator.allTextContents(); }
    public int count() { return locator.count(); }
    public ElementHandle elementHandle() { return locator.elementHandle(); }
    public List<ElementHandle> elementHandles() { return locator.elementHandles(); }
    public String getAttribute(String name) { return locator.getAttribute(name); }
    public String getAttribute(String name, Locator.GetAttributeOptions options) { return locator.getAttribute(name, options); }
    public FrameLocator contentFrame() { return locator.contentFrame(); }
    public FrameLocator frameLocator(String selector) { return locator.frameLocator(selector); }
    public String innerHTML() { return locator.innerHTML(); }
    public String innerHTML(Locator.InnerHTMLOptions options) { return locator.innerHTML(options); }
    public String innerText() { return locator.innerText(); }
    public String innerText(Locator.InnerTextOptions options) { return locator.innerText(options); }
    public String inputValue() { return locator.inputValue(); }
    public String inputValue(Locator.InputValueOptions options) { return locator.inputValue(options); }
    public boolean isChecked() { return locator.isChecked(); }
    public boolean isChecked(Locator.IsCheckedOptions options) { return locator.isChecked(options); }
    public boolean isDisabled() { return locator.isDisabled(); }
    public boolean isDisabled(Locator.IsDisabledOptions options) { return locator.isDisabled(options); }
    public boolean isEditable() { return locator.isEditable(); }
    public boolean isEditable(Locator.IsEditableOptions options) { return locator.isEditable(options); }
    public boolean isEnabled() { return locator.isEnabled(); }
    public boolean isEnabled(Locator.IsEnabledOptions options) { return locator.isEnabled(options); }
    public boolean isHidden() { return locator.isHidden(); }
    public boolean isHidden(Locator.IsHiddenOptions options) { return locator.isHidden(options); }
    public boolean isVisible() { return locator.isVisible(); }
    public boolean isVisible(Locator.IsVisibleOptions options) { return locator.isVisible(options); }
    public byte[] screenshot() { return locator.screenshot(); }
    public byte[] screenshot(Locator.ScreenshotOptions options) { return locator.screenshot(options); }
    public List<String> selectOption(String... values) { return locator.selectOption(values); }
    public List<String> selectOption(String[] values, Locator.SelectOptionOptions options) { return locator.selectOption(values, options); }
    public List<String> selectOption(SelectOption... options) { return locator.selectOption(options); }
    public List<String> selectOption(SelectOption[] options, Locator.SelectOptionOptions selectOptions) { return locator.selectOption(options, selectOptions); }
    public List<String> selectOption(ElementHandle... handles) { return locator.selectOption(handles); }
    public List<String> selectOption(ElementHandle[] handles, Locator.SelectOptionOptions options) { return locator.selectOption(handles, options); }
    public String textContent() { return locator.textContent(); }
    public String textContent(Locator.TextContentOptions options) { return locator.textContent(options); }

    // =====================================================================
    //  Fluent-действия
    // =====================================================================

    public T nth(int i) { return copyWith(locator.nth(i), "[" + i + "]"); }
    public T first() { return copyWith(locator.first(), "[first]"); }
    public T last() { return copyWith(locator.last(), "[last]"); }
    public List<T> all() { return locator.all().stream().map(l -> copyWith(l, "")).toList(); }

    @SuppressWarnings("unchecked")
    protected T copyWith(Locator newLocator, String titleSuffix) {
        try {
            java.lang.reflect.Constructor<?> constructor = getClass().getDeclaredConstructor();
            constructor.setAccessible(true);
            T copy = (T) constructor.newInstance();
            copy.locator = newLocator;
            copy.elementTitle = elementTitle + titleSuffix;
            copy.init();
            return copy;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot copy " + getClass().getName(), e);
        }
    }

    @Step("Пользователь выполняет 'blur' для [{this.elementTitle}]")
    public T blur() { locator.blur(); return self(); }

    @Step("Пользователь выполняет 'blur' для [{this.elementTitle}], options={0}")
    public T blur(Locator.BlurOptions options) { locator.blur(options); return self(); }

    @Step("Пользователь выполняет 'check' для [{this.elementTitle}]")
    public T check() { log.debug("Отмечаю элемент '{}'", elementTitle); locator.check(); return self(); }

    @Step("Пользователь выполняет 'check' для [{this.elementTitle}], options={0}")
    public T check(Locator.CheckOptions options) { locator.check(options); return self(); }

    @Step("Пользователь выполняет 'clear' для [{this.elementTitle}]")
    public T clear() { locator.clear(); return self(); }

    @Step("Пользователь выполняет 'clear' для [{this.elementTitle}], options={0}")
    public T clear(Locator.ClearOptions options) { locator.clear(options); return self(); }

    @Step("Пользователь выполняет 'клик' по [{this.elementTitle}]")
    public T click() { log.debug("Кликаю по элементу '{}'", elementTitle); locator.click(); return self(); }

    @Step("Пользователь выполняет 'клик' по [{this.elementTitle}], options={0}")
    public T click(Locator.ClickOptions options) { locator.click(options); return self(); }

    @Step("Пользователь выполняет 'двойной клик' по [{this.elementTitle}]")
    public T dblclick() { locator.dblclick(); return self(); }

    @Step("Пользователь выполняет 'двойной клик' по [{this.elementTitle}], options={0}")
    public T dblclick(Locator.DblclickOptions options) { locator.dblclick(options); return self(); }

    @Step("Пользователь выполняет 'dispatchEvent' для [{this.elementTitle}]")
    public T dispatchEvent(String type) { locator.dispatchEvent(type); return self(); }

    @Step("Пользователь выполняет 'dispatchEvent' для [{this.elementTitle}], options={0}")
    public T dispatchEvent(String type, Locator.DispatchEventOptions options) { locator.dispatchEvent(type, options); return self(); }

    @Step("Пользователь заполняет значением {0} [{this.elementTitle}]")
    public T fill(String value) { log.debug("Заполняю элемент '{}'", elementTitle); locator.fill(value); return self(); }

    @Step("Пользователь заполняет значением {0} [{this.elementTitle}], options={0}")
    public T fill(String value, Locator.FillOptions options) { locator.fill(value, options); return self(); }

    @Step("Пользователь заполняет секретом [{this.elementTitle}]")
    public T fillMasked(@Param(mode = MASKED) String value) { log.debug("Заполняю секретное поле '{}'", elementTitle); locator.fill(value); return self(); }

    @Step("Пользователь заполняет секретом [{this.elementTitle}]")
    public T fillMasked(@Param(mode = MASKED) String value, Locator.FillOptions options) { locator.fill(value, options); return self(); }

    @Step("Пользователь выполняет 'focus' для [{this.elementTitle}]")
    public T focus() { locator.focus(); return self(); }

    @Step("Пользователь выполняет 'focus' для [{this.elementTitle}], options={0}")
    public T focus(Locator.FocusOptions options) { locator.focus(options); return self(); }

    @Step("Пользователь наводит курсор на [{this.elementTitle}]")
    public T hover() { log.debug("Навожу курсор на '{}'", elementTitle); locator.hover(); return self(); }

    @Step("Пользователь наводит курсор на [{this.elementTitle}], options={0}")
    public T hover(Locator.HoverOptions options) { locator.hover(options); return self(); }

    @Step("Пользователь нажимает клавишу '{0}' для [{this.elementTitle}]")
    public T press(String key) { log.debug("Нажимаю клавишу '{}' в '{}'", key, elementTitle); locator.press(key); return self(); }

    @Step("Пользователь нажимает клавишу '{0}' для [{this.elementTitle}], options={1}")
    public T press(String key, Locator.PressOptions options) { locator.press(key, options); return self(); }

    @Step("Пользователь выполняет вводит посимвольно значение '{0}' в [{this.elementTitle}]")
    public T pressSequentially(String text) { locator.pressSequentially(text); return self(); }

    @Step("Пользователь выполняет вводит посимвольно значение '{0}' в [{this.elementTitle}], options={0}")
    public T pressSequentially(String text, Locator.PressSequentiallyOptions options) { locator.pressSequentially(text, options); return self(); }

    @Step("Пользователь выполняет вводит посимвольно секрет в [{this.elementTitle}]")
    public T pressSequentiallyMasked(@Param(mode = MASKED) String text) { locator.pressSequentially(text); return self(); }

    @Step("Пользователь выполняет вводит посимвольно секрет в [{this.elementTitle}], options={0}")
    public T pressSequentiallyMasked(@Param(mode = MASKED) String text, Locator.PressSequentiallyOptions options) { locator.pressSequentially(text, options); return self(); }

    @Step("Пользователь скроллит к [{this.elementTitle}]")
    public T scrollIntoViewIfNeeded() { locator.scrollIntoViewIfNeeded(); return self(); }

    @Step("Пользователь скроллит к [{this.elementTitle}], options={0}")
    public T scrollIntoViewIfNeeded(Locator.ScrollIntoViewIfNeededOptions options) { locator.scrollIntoViewIfNeeded(options); return self(); }

    @Step("Пользователь выбирает весь текст в [{this.elementTitle}]")
    public T selectText() { locator.selectText(); return self(); }

    @Step("Пользователь выбирает весь текст в [{this.elementTitle}], options={0}")
    public T selectText(Locator.SelectTextOptions options) { locator.selectText(options); return self(); }

    @Step("Пользователь устанавливает состояние '{0}' для [{this.elementTitle}]")
    public T setChecked(boolean checked) { locator.setChecked(checked); return self(); }

    @Step("Пользователь устанавливает состояние '{0}' для [{this.elementTitle}], options={1}")
    public T setChecked(boolean checked, Locator.SetCheckedOptions options) { locator.setChecked(checked, options); return self(); }

    @Step("Пользователь загружает файл в [{this.elementTitle}]")
    public T setInputFiles(Path... files) { locator.setInputFiles(files); return self(); }

    @Step("Пользователь загружает файл в [{this.elementTitle}], options={0}")
    public T setInputFiles(Path[] files, Locator.SetInputFilesOptions options) { locator.setInputFiles(files, options); return self(); }

    @Step("Пользователь загружает файл в [{this.elementTitle}]")
    public T setInputFiles(FilePayload... files) { locator.setInputFiles(files); return self(); }

    @Step("Пользователь загружает файл в [{this.elementTitle}], options={0}")
    public T setInputFiles(FilePayload[] files, Locator.SetInputFilesOptions options) { locator.setInputFiles(files, options); return self(); }

    @Step("Пользователь выполняет 'tap' по [{this.elementTitle}]")
    public T tap() { locator.tap(); return self(); }

    @Step("Пользователь выполняет 'tap' по [{this.elementTitle}], options={0}")
    public T tap(Locator.TapOptions options) { locator.tap(options); return self(); }

    @Step("Пользователь вводит текст '{0}' в [{this.elementTitle}]")
    public T type(String text) { locator.type(text); return self(); }

    @Step("Пользователь вводит текст '{0}' в [{this.elementTitle}], options={1}")
    public T type(String text, Locator.TypeOptions options) { locator.type(text, options); return self(); }

    @Step("Пользователь снимает выделение 'check' у [{this.elementTitle}]")
    public T uncheck() { log.debug("Снимаю отметку с '{}'", elementTitle); locator.uncheck(); return self(); }

    @Step("Пользователь снимает выделение 'check' у [{this.elementTitle}], options={0}")
    public T uncheck(Locator.UncheckOptions options) { locator.uncheck(options); return self(); }

    @Step("Пользователь ожидает [{this.elementTitle}]")
    public T waitFor() { locator.waitFor(); return self(); }

    @Step("Пользователь ожидает [{this.elementTitle}], options={0}")
    public T waitFor(Locator.WaitForOptions options) { locator.waitFor(options); return self(); }
}