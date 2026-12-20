package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Button;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.element.FileInput;

import java.nio.file.Path;

@PageObject(name = "File Upload")
public class FileUploadPage extends BasePage<FileUploadPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//input[@id='file-upload']")
    @Required
    @ElementTitle("Поле выбора файла")
    public FileInput fileInput;

    @FindByXpath("//input[@id='file-submit']")
    @Required
    @ElementTitle("Кнопка Upload")
    public Button uploadButton;

    @FindByXpath("//div[@id='content']//h3")
    @ElementTitle("Заголовок результата загрузки")
    public Div uploadedHeading;

    @FindByXpath("//div[@id='uploaded-files']")
    @ElementTitle("Список загруженных файлов")
    public Div uploadedFiles;

    @Override
    protected String path() {
        return "/upload";
    }

    

    @Step("Загружаю файл '{0}'")
    public FileUploadPage uploadFile(Path file) {
        fileInput.uploadFile(file);
        uploadButton.clickButton();
        return this;
    }

    @Step("Проверяю, что файл '{0}' успешно загружен")
    public FileUploadPage assertUploaded(String fileName) {
        uploadedHeading.assertContainsText("File Uploaded!");
        uploadedFiles.assertContainsText(fileName);
        return this;
    }
}
