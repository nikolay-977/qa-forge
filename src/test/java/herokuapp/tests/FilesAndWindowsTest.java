package herokuapp.tests;

import com.microsoft.playwright.Page;
import herokuapp.base.BaseTest;
import herokuapp.pages.DynamicControlsPage;
import herokuapp.pages.DynamicLoadingPage;
import herokuapp.pages.FileDownloadPage;
import herokuapp.pages.FileUploadPage;
import herokuapp.pages.FramesPage;
import herokuapp.pages.ModernFileDownloadPage;
import herokuapp.pages.MultipleWindowsPage;
import herokuapp.pages.RedirectLinkPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.playwright.factory.core.PlaywrightPageFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

class FilesAndWindowsTest extends BaseTest {

    @Test
    @DisplayName("File Upload — загрузка временного файла")
    void fileUpload(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("upload-test.txt");
        Files.writeString(file, "hello herokuapp");

        FileUploadPage pageObject = PlaywrightPageFactory.create(page, FileUploadPage.class);
        pageObject.open()
                .assertOpened()
                .uploadFile(file)
                .assertUploaded("upload-test.txt");
    }

    @Test
    @DisplayName("File Download — скачивание файла из списка")
    void fileDownload() {
        FileDownloadPage pageObject = PlaywrightPageFactory.create(page, FileDownloadPage.class);
        pageObject.open()
                .assertOpened()
                .downloadLinks.assertNotHasCount(0);
        pageObject.downloadFirstFile();
    }

    @Test
    @DisplayName("Modern File Download — скачивание CSV, созданного в браузере")
    void modernFileDownload() {
        ModernFileDownloadPage pageObject =
                PlaywrightPageFactory.create(page, ModernFileDownloadPage.class);
        pageObject.open()
                .assertOpened()
                .downloadBlobCsv();
        pageObject.assertStatusContains("report.csv");
    }

    @Test
    @DisplayName("Dynamic Loading — пример 1 (скрытый элемент)")
    void dynamicLoadingExample1() {
        DynamicLoadingPage pageObject = PlaywrightPageFactory.create(page, DynamicLoadingPage.class);
        pageObject.open()
                .openExample1()
                .clickStart()
                .assertLoaded();
    }

    @Test
    @DisplayName("Dynamic Loading — пример 2 (элемент добавляется после загрузки)")
    void dynamicLoadingExample2() {
        DynamicLoadingPage pageObject = PlaywrightPageFactory.create(page, DynamicLoadingPage.class);
        pageObject.open()
                .openExample2()
                .clickStart()
                .assertLoaded();
    }

    @Test
    @DisplayName("Dynamic Controls — удаление и возврат чекбокса")
    void dynamicControlsCheckbox() {
        DynamicControlsPage pageObject = PlaywrightPageFactory.create(page, DynamicControlsPage.class);
        pageObject.open()
                .assertOpened()
                .clickCheckboxButton()
                .assertCheckboxHidden()
                .clickCheckboxButton()
                .assertCheckboxVisible();
    }

    @Test
    @DisplayName("Dynamic Controls — включение и выключение поля ввода")
    void dynamicControlsInput() {
        DynamicControlsPage pageObject = PlaywrightPageFactory.create(page, DynamicControlsPage.class);
        pageObject.open()
                .assertInputDisabled()
                .clickInputButton()
                .assertInputEnabled()
                .clickInputButton()
                .assertInputDisabled();
    }

    @Test
    @DisplayName("Frames — ссылки на вложенные фреймы доступны")
    void frames() {
        FramesPage pageObject = PlaywrightPageFactory.create(page, FramesPage.class);
        pageObject.open()
                .assertOpened()
                .assertLinksVisible();
    }

    @Test
    @DisplayName("Redirect Link — редирект на Status Codes")
    void redirectLink() {
        RedirectLinkPage pageObject = PlaywrightPageFactory.create(page, RedirectLinkPage.class);
        pageObject.open()
                .assertOpened()
                .clickRedirect()
                .assertRedirectedToStatusCodes();
    }

    @Test
    @DisplayName("Multiple Windows — открытие нового окна")
    void multipleWindows() {
        MultipleWindowsPage pageObject = PlaywrightPageFactory.create(page, MultipleWindowsPage.class);
        pageObject.open().assertOpened();
        Page newWindow = pageObject.clickAndWaitNewWindow();
        assertThat(newWindow).hasURL(Pattern.compile(".*/windows/new"));
        newWindow.close();
    }
}
