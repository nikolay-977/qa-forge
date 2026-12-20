package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import com.microsoft.playwright.Download;
import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Button;
import ru.playwright.factory.element.Div;

@PageObject(name = "Modern File Download")
public class ModernFileDownloadPage extends BasePage<ModernFileDownloadPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//button[@id='blob-download']")
    @Required
    @ElementTitle("Кнопка скачивания CSV, созданного в браузере")
    public Button blobDownloadButton;

    @FindByXpath("//p[@id='download-status']")
    @ElementTitle("Статус скачивания")
    public Div downloadStatus;

    @Override
    protected String path() {
        return "/download_modern";
    }

    

    @Step("Скачиваю CSV, созданный в браузере")
    public Download downloadBlobCsv() {
        return page.waitForDownload(() -> blobDownloadButton.clickButton());
    }

    @Step("Проверяю, что статус скачивания содержит '{0}'")
    public ModernFileDownloadPage assertStatusContains(String expected) {
        downloadStatus.assertContainsText(expected);
        return this;
    }
}
