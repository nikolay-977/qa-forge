package ru.playwright.factory.core;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByAltText;
import ru.playwright.factory.annotation.FindByLabel;
import ru.playwright.factory.annotation.FindByPlaceholder;
import ru.playwright.factory.annotation.FindByRole;
import ru.playwright.factory.annotation.FindByTestId;
import ru.playwright.factory.annotation.FindByText;
import ru.playwright.factory.annotation.FindByTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.Frame;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.UiElement;

import com.microsoft.playwright.FrameLocator;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Фактори для создания Page Object инстансов на основе Playwright {@code Page}.
 *
 * <p>Для каждого поля класса, помеченного аннотацией локатора
 * ({@link FindByXpath}, {@link FindByRole}) или фрейма ({@link Frame}), фабрика
 * резолвит {@link Locator} / {@link FrameLocator} привязанный к переданной {@code Page}.
 * Локаторы резолвятся лениво.
 *
 * <p>Поддерживаются наследники {@link UiElement} (обёртки локатора) с {@code @FindBy*}
 * и наследники {@link UiFrame} (обёртки фрейма) с {@code @Frame}.
 */
public final class PlaywrightPageFactory {

    private static final Logger log = LoggerFactory.getLogger(PlaywrightPageFactory.class);

    private final Page page;

    private PlaywrightPageFactory(Page page) {
        this.page = page;
    }

    /**
     * Создаёт страницу-объект по классу.
     *
     * @param page    инстанс Playwright страницы
     * @param pageClass класс Page Object
     * @return инстанс pageClass с инжектированными локаторами
     */
    public static <T> T create(Page page, Class<T> pageClass) {
        return new PlaywrightPageFactory(page).create(pageClass);
    }

    private <T> T create(Class<T> pageClass) {
        PageObject annotation = pageClass.getAnnotation(PageObject.class);
        if (annotation == null) {
            throw new IllegalArgumentException(
                    "Class " + pageClass.getName() + " must be annotated with @PageObject");
        }
        log.debug("Создаю Page Object '{}' ({})", pageClass.getSimpleName(), annotation.name());
        try {
            T instance = pageClass.getDeclaredConstructor().newInstance();
            if (instance instanceof AbstractPage abstractPage) {
                setBaseFields(abstractPage, annotation.name());
            }
            injectFields(instance, pageClass);
            log.debug("Page Object '{}' инициализирован", pageClass.getSimpleName());
            return instance;
        } catch (Exception e) {
            throw new PlaywrightPageFactoryException(
                    "Failed to create page object " + pageClass.getName(), e);
        }
    }

    private void setBaseFields(AbstractPage abstractPage, String name)
            throws IllegalAccessException, NoSuchFieldException {
        Field pageField = AbstractPage.class.getDeclaredField("page");
        pageField.setAccessible(true);
        pageField.set(abstractPage, page);

        Field nameField = AbstractPage.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(abstractPage, name);
    }

    private void injectFields(Object instance, Class<?> pageClass) throws IllegalAccessException {
        Map<String, Locator> locators = new HashMap<>();
        Map<String, Object> scopes = new HashMap<>();   // имя поля -> Page|Locator|FrameLocator
        Map<String, Field> fields = new HashMap<>();

        for (Class<?> current = pageClass; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                fields.putIfAbsent(field.getName(), field);
            }
        }

        // Проход 1: поля без parent() — резолвятся от Page напрямую, включая фреймы.
        for (Field field : fields.values()) {
            field.setAccessible(true);
            Object value = resolveField(field, null);
            registerScope(value, field.getName(), locators, scopes);
            if (value != null) {
                field.set(instance, value);
            }
        }

        // Проход 2: поля с parent() — резолвятся относительно родительского контекста.
        for (Field field : fields.values()) {
            String parentName = parentOf(field);
            if (parentName == null || parentName.isEmpty()) {
                continue;
            }
            Object parent = scopes.get(parentName);
            if (parent == null) {
                throw new IllegalArgumentException(
                        "Parent locator/frame '" + parentName + "' not found "
                                + "(referenced from field " + field.getName() + ")");
            }
            Object value = resolveField(field, parent);
            registerScope(value, field.getName(), locators, scopes);
            if (value != null) {
                field.set(instance, value);
            }
        }
    }

    private void registerScope(Object value, String name,
                               Map<String, Locator> locators, Map<String, Object> scopes) {
        if (value instanceof Locator locator) {
            locators.put(name, locator);
            scopes.put(name, locator);
        } else if (value instanceof UiElement element) {
            scopes.put(name, element.getLocator());
        } else if (value instanceof FrameLocator frameLocator) {
            scopes.put(name, frameLocator);
        } else if (value instanceof UiFrame frame) {
            scopes.put(name, frame.getFrameLocator());
        }
    }

    private static String parentOf(Field field) {
        if (field.isAnnotationPresent(FindByXpath.class)) return field.getAnnotation(FindByXpath.class).parent();
        if (field.isAnnotationPresent(FindByRole.class)) return field.getAnnotation(FindByRole.class).parent();
        if (field.isAnnotationPresent(FindByLabel.class)) return field.getAnnotation(FindByLabel.class).parent();
        if (field.isAnnotationPresent(FindByPlaceholder.class)) return field.getAnnotation(FindByPlaceholder.class).parent();
        if (field.isAnnotationPresent(FindByText.class)) return field.getAnnotation(FindByText.class).parent();
        if (field.isAnnotationPresent(FindByAltText.class)) return field.getAnnotation(FindByAltText.class).parent();
        if (field.isAnnotationPresent(FindByTitle.class)) return field.getAnnotation(FindByTitle.class).parent();
        if (field.isAnnotationPresent(FindByTestId.class)) return field.getAnnotation(FindByTestId.class).parent();
        return null;
    }

    private Object resolveField(Field field, Object parent) {
        Class<?> type = field.getType();

        if (type.equals(Page.class)) {
            return page;
        }

        // Фрейм (FrameLocator или наследник UiFrame) с @Frame.
        if (type.equals(FrameLocator.class) || UiFrame.class.isAssignableFrom(type)) {
            return createFrame(field, parent);
        }

        Locator resolved = resolveLocator(field, parent);
        if (type.equals(Locator.class)) {
            return resolved;
        }

        if (UiElement.class.isAssignableFrom(type)) {
            if (resolved == null) {
                throw new IllegalArgumentException(
                        "UiElement field " + field.getName()
                                + " must have exactly one @FindBy annotation");
            }
            return createUiElement(field, type, resolved);
        }

        return null;
    }

    private Object createFrame(Field field, Object parent) {
        Frame frame = field.getAnnotation(Frame.class);
        if (frame == null) {
            throw new IllegalArgumentException(
                    "Field " + field.getName() + " of frame type must be annotated with @Frame");
        }
        FrameLocator f = null;
        if (parent instanceof FrameLocator parentFrame) {
            f = parentFrame.frameLocator(frame.value());
        } else if (parent instanceof Locator parentLocator) {
            f = parentLocator.frameLocator(frame.value());
        } else {
            f = page.frameLocator(frame.value());
        }

        Class<?> type = field.getType();
        if (type.equals(FrameLocator.class)) {
            return f;
        }
        return createUiFrame(field, type, f, frame.name());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Object createUiFrame(Field field, Class<?> type, FrameLocator f, String defaultName) {
        String name = field.getAnnotation(Frame.class).name();
        if (name == null || name.isEmpty()) {
            name = defaultName;
        }
        try {
            return UiFrame.wrap((UiFrame) type.getDeclaredConstructor().newInstance(), f, name);
        } catch (Exception e) {
            throw new PlaywrightPageFactoryException(
                    "Failed to create UiFrame for field " + field.getName()
                            + " of type " + type.getName(), e);
        }
    }

    // Резолвит Locator по аннотациям @FindBy* от контекста parent (Page/Locator/FrameLocator).
    private Locator resolveLocator(Field field, Object parent) {
        int count = 0;
        Locator locator = null;

        if (field.isAnnotationPresent(FindByXpath.class)) {
            count++;
            String xpath = field.getAnnotation(FindByXpath.class).value();
            locator = by(parent,
                    p -> p.locator(xpath),
                    l -> l.locator(xpath),
                    fl -> fl.locator(xpath));
        }
        if (field.isAnnotationPresent(FindByRole.class)) {
            count++;
            FindByRole byRole = field.getAnnotation(FindByRole.class);
            String roleName = byRole.name();
            locator = by(parent,
                    p -> p.getByRole(byRole.role(), new Page.GetByRoleOptions().setName(roleName)),
                    l -> l.getByRole(byRole.role(), new Locator.GetByRoleOptions().setName(roleName)),
                    fl -> fl.getByRole(byRole.role(), new FrameLocator.GetByRoleOptions().setName(roleName)));
        }
        if (field.isAnnotationPresent(FindByLabel.class)) {
            count++;
            String v = field.getAnnotation(FindByLabel.class).value();
            locator = by(parent, p -> p.getByLabel(v), l -> l.getByLabel(v), fl -> fl.getByLabel(v));
        }
        if (field.isAnnotationPresent(FindByPlaceholder.class)) {
            count++;
            String v = field.getAnnotation(FindByPlaceholder.class).value();
            locator = by(parent, p -> p.getByPlaceholder(v), l -> l.getByPlaceholder(v), fl -> fl.getByPlaceholder(v));
        }
        if (field.isAnnotationPresent(FindByText.class)) {
            count++;
            String v = field.getAnnotation(FindByText.class).value();
            locator = by(parent, p -> p.getByText(v), l -> l.getByText(v), fl -> fl.getByText(v));
        }
        if (field.isAnnotationPresent(FindByAltText.class)) {
            count++;
            String v = field.getAnnotation(FindByAltText.class).value();
            locator = by(parent, p -> p.getByAltText(v), l -> l.getByAltText(v), fl -> fl.getByAltText(v));
        }
        if (field.isAnnotationPresent(FindByTitle.class)) {
            count++;
            String v = field.getAnnotation(FindByTitle.class).value();
            locator = by(parent, p -> p.getByTitle(v), l -> l.getByTitle(v), fl -> fl.getByTitle(v));
        }
        if (field.isAnnotationPresent(FindByTestId.class)) {
            count++;
            String v = field.getAnnotation(FindByTestId.class).value();
            locator = by(parent, p -> p.getByTestId(v), l -> l.getByTestId(v), fl -> fl.getByTestId(v));
        }

        if (count > 1) {
            throw new IllegalArgumentException(
                    "Locator field " + field.getName()
                            + " must have at most one @FindBy annotation, found " + count);
        }
        return locator;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Object createUiElement(Field field, Class<?> type, Locator locator) {
        String title = elementTitleFor(field);
        try {
            UiElement element = UiElement.wrap(
                    (UiElement) type.getDeclaredConstructor().newInstance(),
                    locator, title);
            return element;
        } catch (Exception e) {
            throw new PlaywrightPageFactoryException(
                    "Failed to create UiElement for field " + field.getName()
                            + " of type " + type.getName(), e);
        }
    }

    // Значение elementTitle: из @ElementTitle на поле, иначе из @ElementTitle на типе.
    private String elementTitleFor(Field field) {
        ElementTitle onField = field.getAnnotation(ElementTitle.class);
        if (onField != null) {
            return onField.value();
        }
        ElementTitle onType = field.getType().getAnnotation(ElementTitle.class);
        return onType != null ? onType.value() : null;
    }

    // Локатор от Page, Locator или FrameLocator в зависимости от контекста parent.
    private Locator by(Object parent,
                       java.util.function.Function<Page, Locator> fromPage,
                       java.util.function.Function<Locator, Locator> fromLocator,
                       java.util.function.Function<FrameLocator, Locator> fromFrame) {
        if (parent instanceof FrameLocator frame) {
            return fromFrame.apply(frame);
        }
        if (parent instanceof Locator locator) {
            return fromLocator.apply(locator);
        }
        return fromPage.apply(page);
    }
}