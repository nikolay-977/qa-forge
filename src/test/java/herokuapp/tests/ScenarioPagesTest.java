package herokuapp.tests;

import herokuapp.base.BaseTest;
import herokuapp.pages.AbTestPage;
import herokuapp.pages.BrowserPermissionsPage;
import herokuapp.pages.ChatPage;
import herokuapp.pages.DragAndDropPage;
import herokuapp.pages.ExitIntentPage;
import herokuapp.pages.GeolocationPage;
import herokuapp.pages.InfiniteScrollPage;
import herokuapp.pages.LargeFormPage;
import herokuapp.pages.SlowFailingApiPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.playwright.factory.core.PlaywrightPageFactory;

import java.util.List;


/**
 * Сценарные тесты для страниц, которым была добавлена только smoke-проверка.
 */
class ScenarioPagesTest extends BaseTest {

    @BeforeEach
    void setUpScenarioContext() {
        replaceContext(defaultContextOptions()
                .setPermissions(List.of("geolocation", "notifications", "clipboard-read", "clipboard-write"))
                .setGeolocation(new com.microsoft.playwright.options.Geolocation(55.7558, 37.6173)));
    }

    @Test
    @DisplayName("Chat — присоединение к чату и отправка сообщения")
    void chatFlow() {
        ChatPage pageObject = PlaywrightPageFactory.create(page, ChatPage.class);
        String user = "user" + System.nanoTime() % 100000;
        pageObject.open()
                .assertOpened()
                .join(user)
                .sendMessage("hello-chat")
                .assertMessageShown(user + ": hello-chat");
    }

    @Test
    @DisplayName("Slow & Failing API — успешный вызов API без задержки")
    void slowApiSuccess() {
        SlowFailingApiPage pageObject = PlaywrightPageFactory.create(page, SlowFailingApiPage.class);
        pageObject.open()
                .assertOpened()
                .configure("0", "0")
                .callApi()
                .assertSuccess();
    }

    @Test
    @DisplayName("Exit Intent — модальное окно показывается при уходе курсора")
    void exitIntent() {
        ExitIntentPage pageObject = PlaywrightPageFactory.create(page, ExitIntentPage.class);
        pageObject.open()
                .assertOpened()
                .triggerExitIntent()
                .assertModalVisible()
                .closeModal()
                .assertModalHidden();
    }

    @Test
    @DisplayName("Drag and Drop — перетаскивание колонки A в колонку B")
    void dragAndDrop() {
        DragAndDropPage pageObject = PlaywrightPageFactory.create(page, DragAndDropPage.class);
        pageObject.open()
                .assertOpened()
                .assertSwapped("A", "B")
                .dragAtoB()
                .assertSwapped("B", "A");
    }

    @Test
    @DisplayName("Geolocation — получение координат по разрешению")
    void geolocation() {
        GeolocationPage pageObject = PlaywrightPageFactory.create(page, GeolocationPage.class);
        pageObject.open()
                .assertOpened()
                .clickWhereAmI()
                .assertCoordinates("55.7558", "37.6173");
    }

    @Test
    @DisplayName("Browser Permissions — копирование и вставка через буфер обмена")
    void browserPermissions() {
        BrowserPermissionsPage pageObject =
                PlaywrightPageFactory.create(page, BrowserPermissionsPage.class);
        pageObject.open()
                .assertOpened()
                .assertStates("granted", "granted")
                .copy()
                .assertClipboardResult("Copied:")
                .paste()
                .assertClipboardResult("Pasted: Copied from the-internet");
    }

    @Test
    @DisplayName("Large Form — отправка формы с большим количеством полей")
    void largeFormSubmit() {
        LargeFormPage pageObject = PlaywrightPageFactory.create(page, LargeFormPage.class);
        pageObject.open()
                .assertOpened()
                .fillBasic("Иван", "Тестов", "us")
                .setExperience("10")
                .experienceValue.assertHasText("10");
        pageObject.submit()
                .assertSubmittedFor("Иван");
    }

    @Test
    @DisplayName("AbstractPage.assertClosed — обязательные элементы невидимы после ухода со страницы")
    void requiredElementsHiddenAfterLeavingPage() {
        AbTestPage pageObject = PlaywrightPageFactory.create(page, AbTestPage.class);
        pageObject.open().assertOpened();
        page.navigate("about:blank");
        pageObject.assertClosed();
    }

    @Test
    @DisplayName("Infinite Scroll — прокрутка загружает новые блоки")
    void infiniteScroll() {
        InfiniteScrollPage pageObject = PlaywrightPageFactory.create(page, InfiniteScrollPage.class);
        pageObject.open()
                .assertOpened()
                .scrollToBottom()
                .assertMoreBlocksLoaded();
    }
}
