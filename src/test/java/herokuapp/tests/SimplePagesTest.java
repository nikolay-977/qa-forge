package herokuapp.tests;

import herokuapp.base.BaseTest;
import herokuapp.pages.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.playwright.factory.core.PlaywrightPageFactory;

import java.util.stream.Stream;

/**
 * Smoke-проверки всех страниц сайта https://the-internet.herokuapp.com/:
 * страница открывается и её заголовок соответствует ожидаемому.
 */
class SimplePagesTest extends BaseTest {

    static Stream<Arguments> pages() {
        return Stream.of(
                Arguments.of(AbTestPage.class, "A/B Testing"),
                Arguments.of(AccessibilityIssuesPage.class, "Accessibility Issues"),
                Arguments.of(BrokenImagesPage.class, "Broken Images"),
                Arguments.of(BrowserPermissionsPage.class, "Browser Permissions"),
                Arguments.of(ChatPage.class, "Chat"),
                Arguments.of(DisappearingElementsPage.class, "Disappearing Elements"),
                Arguments.of(DragAndDropPage.class, "Drag and Drop"),
                Arguments.of(DynamicContentPage.class, "Dynamic Content"),
                Arguments.of(ExitIntentPage.class, "Exit Intent"),
                Arguments.of(FloatingMenuPage.class, "Floating Menu"),
                Arguments.of(GeolocationPage.class, "Geolocation"),
                Arguments.of(IframesAdvancedPage.class, "Advanced Iframes"),
                Arguments.of(InfiniteScrollPage.class, "Infinite Scroll"),
                Arguments.of(JavaScriptErrorPage.class, "JavaScript onload event error"),
                Arguments.of(JqueryUiMenuPage.class, "JQuery UI Menus"),
                Arguments.of(LargeDeepDomPage.class, "Large & Deep DOM"),
                Arguments.of(LargeFormPage.class, "Large Form"),
                Arguments.of(LocaleTimeZonePage.class, "Locale & Time Zone"),
                Arguments.of(NestedFramesPage.class, "Nested Frames"),
                Arguments.of(PointerEventsPage.class, "Pointer Events"),
                Arguments.of(ShadowDomAdvancedPage.class, "Advanced Shadow DOM"),
                Arguments.of(ShadowDomPage.class, "Shadow DOM"),
                Arguments.of(ShiftingContentPage.class, "Shifting Content"),
                Arguments.of(SlowFailingApiPage.class, "Slow & Failing API"),
                Arguments.of(SlowResourcesPage.class, "Slow Resources"),
                Arguments.of(StatusCodesPage.class, "Status Codes"),
                Arguments.of(SubdirectoriesPage.class, "Subdirectories"),
                Arguments.of(TinymcePage.class, "WYSIWYG Editor"),
                Arguments.of(TyposPage.class, "Typos"),
                Arguments.of(VisualDifferencesPage.class, "Visual Differences")
        );
    }

    @ParameterizedTest(name = "{1} — страница открывается")
    @MethodSource("pages")
    <T extends BasePage<T>> void pageOpens(Class<T> pageClass, String title) {
        T pageObject = PlaywrightPageFactory.create(page, pageClass);
        pageObject.open().assertOpened();
    }
}
