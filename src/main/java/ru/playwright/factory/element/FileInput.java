package ru.playwright.factory.element;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.FilePayload;
import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;

import java.nio.file.Path;
import java.util.List;

/**
 * Поле выбора файла (&lt;input type="file"&gt;). Наследник {@link UiElement}.
 * Позволяет загружать файлы на страницу.
 */
@ElementTitle("Поле загрузки файла")
public class FileInput extends UiElement<FileInput> {

    @Step("Пользователь загружает файл '{0}' в [{this.elementTitle}]")
    public FileInput uploadFile(Path file) {
        setInputFiles(file);
        return self();
    }

    @Step("Пользователь загружает файлы в [{this.elementTitle}]")
    public FileInput uploadFiles(Path... files) {
        setInputFiles(files);
        return self();
    }

    @Step("Пользователь загружает файл '{0}' в [{this.elementTitle}]")
    public FileInput uploadFilePayload(FilePayload file) {
        setInputFiles(file);
        return self();
    }

    @Step("Пользователь очищает выбор файлов у [{this.elementTitle}]")
    public FileInput clearFiles() {
        setInputFiles(new Path[0]);
        return self();
    }

    /** Список выбранных значений (путей) поля файла. */
    @SuppressWarnings("unchecked")
    public List<String> getSelectedFiles() {
        return (List<String>) locator.evaluateAll(
                "el => Array.from(el.files || []).map(f => f.name)");
    }

    /**
     * Универсальный сценарий: клик по элементу → ожидание диалога → загрузка файла.
     * Возвращает {@code this}, чтобы можно было продолжить цепочку на поле.
     */
    @Step("Пользователь нажимает [{this.elementTitle}], ожидает диалог и загружает файл '{0}'")
    public FileInput clickAndUpload(Path file) {
        com.microsoft.playwright.FileChooser fc =
                locator.page().waitForFileChooser(locator::click);
        fc.setFiles(file);
        return self();
    }

    @Step("Пользователь нажимает [{this.elementTitle}], ожидает диалог и загружает файлы")
    public FileInput clickAndUpload(Path... files) {
        com.microsoft.playwright.FileChooser fc =
                locator.page().waitForFileChooser(locator::click);
        fc.setFiles(files);
        return self();
    }

    @Step("Пользователь нажимает [{this.elementTitle}], ожидает диалог и загружает файл '{0}'")
    public FileInput clickAndUpload(FilePayload file) {
        com.microsoft.playwright.FileChooser fc =
                locator.page().waitForFileChooser(locator::click);
        fc.setFiles(file);
        return self();
    }

    @Step("Пользователь нажимает [{this.elementTitle}], ожидает диалог и загружает файлы")
    public FileInput clickAndUpload(FilePayload... files) {
        com.microsoft.playwright.FileChooser fc =
                locator.page().waitForFileChooser(locator::click);
        fc.setFiles(files);
        return self();
    }

    /**
     * Клик с options → ожидание диалога → загрузка файла.
     */
    @Step("Пользователь нажимает [{this.elementTitle}] (options={1}), ожидает диалог и загружает файл '{0}'")
    public FileInput clickAndUpload(Path file, Locator.ClickOptions options) {
        com.microsoft.playwright.FileChooser fc =
                locator.page().waitForFileChooser(() -> locator.click(options));
        fc.setFiles(file);
        return self();
    }

    @Step("Пользователь нажимает [{this.elementTitle}] (options={1}), ожидает диалог и загружает файлы")
    public FileInput clickAndUpload(Path[] files, Locator.ClickOptions options) {
        com.microsoft.playwright.FileChooser fc =
                locator.page().waitForFileChooser(() -> locator.click(options));
        fc.setFiles(files);
        return self();
    }
}