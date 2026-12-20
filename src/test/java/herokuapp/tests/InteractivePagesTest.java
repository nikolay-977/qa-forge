package herokuapp.tests;

import herokuapp.base.BaseTest;
import herokuapp.pages.AddRemoveElementsPage;
import herokuapp.pages.AutocompletePage;
import herokuapp.pages.CanvasPage;
import herokuapp.pages.ChallengingDomPage;
import herokuapp.pages.ContextMenuPage;
import herokuapp.pages.CookieConsentPage;
import herokuapp.pages.DataTablesPage;
import herokuapp.pages.EntryAdPage;
import herokuapp.pages.HoversPage;
import herokuapp.pages.JavaScriptAlertsPage;
import herokuapp.pages.LiveUpdatesPage;
import herokuapp.pages.NativeDialogPage;
import herokuapp.pages.NetworkConsolePage;
import herokuapp.pages.NotificationMessagePage;
import herokuapp.pages.ResponsiveLayoutPage;
import herokuapp.pages.SpaRoutingPage;
import herokuapp.pages.StaleElementPage;
import herokuapp.pages.SvgPage;
import herokuapp.pages.ToastsPage;
import herokuapp.pages.VirtualizedListPage;
import herokuapp.pages.WebSocketPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.playwright.factory.core.PlaywrightPageFactory;


class InteractivePagesTest extends BaseTest {

    @Test
    @DisplayName("Add/Remove Elements — добавление и удаление элементов")
    void addRemoveElements() {
        AddRemoveElementsPage pageObject =
                PlaywrightPageFactory.create(page, AddRemoveElementsPage.class);
        pageObject.open()
                .assertOpened()
                .addElements(2)
                .assertAddedCount(2)
                .deleteFirstAdded()
                .assertAddedCount(1);
    }

    @Test
    @DisplayName("Autocomplete — выбор подсказки")
    void autocomplete() {
        AutocompletePage pageObject = PlaywrightPageFactory.create(page, AutocompletePage.class);
        pageObject.open()
                .assertOpened()
                .typeQuery("ban")
                .selectFirstSuggestion()
                .assertSelected("Banana");
    }

    @Test
    @DisplayName("Canvas — клик по холсту фиксируется в логе")
    void canvas() {
        CanvasPage pageObject = PlaywrightPageFactory.create(page, CanvasPage.class);
        pageObject.open()
                .assertOpened()
                .clickCanvas()
                .assertClickLogged();
    }

    @Test
    @DisplayName("Challenging DOM — таблица содержит 10 строк")
    void challengingDom() {
        ChallengingDomPage pageObject =
                PlaywrightPageFactory.create(page, ChallengingDomPage.class);
        pageObject.open()
                .assertOpened()
                .assertRowsCount(10)
                .assertFirstCell("Iuvaret0");
    }

    @Test
    @DisplayName("Context Menu — правый клик вызывает alert")
    void contextMenu() {
        ContextMenuPage pageObject = PlaywrightPageFactory.create(page, ContextMenuPage.class);
        pageObject.open().assertOpened();
        String[] message = new String[1];
        page.onceDialog(dialog -> {
            message[0] = dialog.message();
            dialog.accept();
        });
        pageObject.rightClickHotSpot();
        page.waitForCondition(() -> "You selected a context menu".equals(message[0]));
    }

    @Test
    @DisplayName("Cookie Consent — открытие настроек cookie")
    void cookieConsent() {
        CookieConsentPage pageObject = PlaywrightPageFactory.create(page, CookieConsentPage.class);
        pageObject.open()
                .assertOpened()
                .clickCustomize()
                .assertSettingsVisible();
    }

    @Test
    @DisplayName("Entry Ad — модальное окно показывается и закрывается")
    void entryAd() {
        EntryAdPage pageObject = PlaywrightPageFactory.create(page, EntryAdPage.class);
        pageObject.open()
                .assertOpened()
                .assertModalVisible()
                .closeModal()
                .assertModalHidden();
    }

    @Test
    @DisplayName("Hovers — при наведении появляется подпись пользователя")
    void hovers() {
        HoversPage pageObject = PlaywrightPageFactory.create(page, HoversPage.class);
        pageObject.open()
                .assertOpened()
                .hoverFirstFigure()
                .assertFirstCaptionContains("name: user1");
    }

    @Test
    @DisplayName("JavaScript Alerts — JS Alert")
    void jsAlert() {
        JavaScriptAlertsPage pageObject =
                PlaywrightPageFactory.create(page, JavaScriptAlertsPage.class);
        pageObject.open().assertOpened();
        page.onceDialog(dialog -> dialog.accept());
        pageObject.clickAlert()
                .assertResultContains("You successfully clicked an alert");
    }

    @Test
    @DisplayName("JavaScript Alerts — JS Confirm (Cancel)")
    void jsConfirm() {
        JavaScriptAlertsPage pageObject =
                PlaywrightPageFactory.create(page, JavaScriptAlertsPage.class);
        pageObject.open();
        page.onceDialog(dialog -> dialog.dismiss());
        pageObject.clickConfirm()
                .assertResultContains("You clicked: Cancel");
    }

    @Test
    @DisplayName("JavaScript Alerts — JS Prompt")
    void jsPrompt() {
        JavaScriptAlertsPage pageObject =
                PlaywrightPageFactory.create(page, JavaScriptAlertsPage.class);
        pageObject.open();
        page.onceDialog(dialog -> dialog.accept("Hello"));
        pageObject.clickPrompt()
                .assertResultContains("You entered: Hello");
    }

    @Test
    @DisplayName("Live Updates — получение события от сервера")
    void liveUpdates() {
        LiveUpdatesPage pageObject = PlaywrightPageFactory.create(page, LiveUpdatesPage.class);
        pageObject.open()
                .assertOpened()
                .clickStart()
                .assertUpdateReceived();
    }

    @Test
    @DisplayName("Native Dialog — модальный диалог подтверждается")
    void nativeDialog() {
        NativeDialogPage pageObject = PlaywrightPageFactory.create(page, NativeDialogPage.class);
        pageObject.open()
                .assertOpened()
                .openModal()
                .assertModalVisible()
                .typeName("Иван")
                .confirm()
                .assertResultContains("Modal dialog closed with: confirm (name: Иван)");
    }

    @Test
    @DisplayName("Network & Console — Fetch JSON пишет событие в лог")
    void networkConsole() {
        NetworkConsolePage pageObject = PlaywrightPageFactory.create(page, NetworkConsolePage.class);
        pageObject.open()
                .assertOpened()
                .clickFetchJson()
                .assertEventLogContains("Fetched JSON");
    }

    @Test
    @DisplayName("Notification Message — загрузка нового уведомления")
    void notificationMessage() {
        NotificationMessagePage pageObject =
                PlaywrightPageFactory.create(page, NotificationMessagePage.class);
        pageObject.open()
                .assertOpened()
                .loadNewMessage()
                .assertFlashVisible();
    }

    @Test
    @DisplayName("Responsive Layout — мобильное меню открывается и работает")
    void responsiveLayout() {
        page.setViewportSize(500, 800);
        ResponsiveLayoutPage pageObject =
                PlaywrightPageFactory.create(page, ResponsiveLayoutPage.class);
        pageObject.open()
                .assertOpened()
                .toggleMenu()
                .assertMenuVisible()
                .clickHome()
                .assertNavResultContains("You clicked Home");
    }

    @Test
    @DisplayName("SPA Routing — переход в представление About без перезагрузки")
    void spaRouting() {
        SpaRoutingPage pageObject = PlaywrightPageFactory.create(page, SpaRoutingPage.class);
        pageObject.open()
                .assertOpened()
                .clickAbout()
                .assertAboutView();
    }

    @Test
    @DisplayName("SVG — клик по столбцу диаграммы обновляет результат")
    void svg() {
        SvgPage pageObject = PlaywrightPageFactory.create(page, SvgPage.class);
        pageObject.open()
                .assertOpened()
                .clickApplesBar()
                .assertResultContains("Selected Apples: 120");
    }

    @Test
    @DisplayName("Sortable Data Tables — обе таблицы содержат по 4 строки")
    void dataTables() {
        DataTablesPage pageObject = PlaywrightPageFactory.create(page, DataTablesPage.class);
        pageObject.open()
                .assertOpened()
                .assertTable1Rows(4)
                .assertTable2Rows(4);
    }

    @Test
    @DisplayName("Stale Element — перестроение списка")
    void staleElement() {
        StaleElementPage pageObject = PlaywrightPageFactory.create(page, StaleElementPage.class);
        pageObject.open()
                .assertOpened()
                .assertItemsCount(3)
                .clickRebuild()
                .assertRenderCountContains("Rebuilt 1 time")
                .assertItemsCount(3);
    }

    @Test
    @DisplayName("Toasts — показ success toast")
    void toasts() {
        ToastsPage pageObject = PlaywrightPageFactory.create(page, ToastsPage.class);
        pageObject.open()
                .assertOpened()
                .clickSuccessToast()
                .assertToastContains("Saved successfully");
    }

    @Test
    @DisplayName("Virtualized List — строки отрисованы в DOM")
    void virtualizedList() {
        VirtualizedListPage pageObject =
                PlaywrightPageFactory.create(page, VirtualizedListPage.class);
        pageObject.open()
                .assertOpened()
                .assertRowsRendered();
    }

    @Test
    @DisplayName("WebSocket — подключение и эхо-сообщение")
    void webSocket() {
        WebSocketPage pageObject = PlaywrightPageFactory.create(page, WebSocketPage.class);
        pageObject.open()
                .assertOpened()
                .connect()
                .assertConnected()
                .sendMessage("hello")
                .assertMessageReceived("Echo: hello");
    }
}
