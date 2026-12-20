package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import com.microsoft.playwright.Download;
import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Div;

@PageObject(name = "File Download")
public class FileDownloadPage extends BasePage<FileDownloadPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//div[@id='content']//a[starts-with(@href, 'download/')]")
    @ElementTitle("Ссылка для скачивания файла")
    public Div downloadLinks;

    @Override
    protected String path() {
        return "/download";
    }

    

    @Step("Скачиваю первый доступный файл из списка")
    public Download downloadFirstFile() {
        downloadLinks.first().waitFor();
        return page.waitForDownload(() -> downloadLinks.first().click());
    }
}
