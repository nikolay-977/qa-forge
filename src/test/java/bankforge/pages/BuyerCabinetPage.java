package bankforge.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import io.qameta.allure.Step;
import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByTestId;
import ru.qaforge.annotation.PageObject;
import ru.qaforge.annotation.Required;
import ru.qaforge.config.TestConfigProvider;
import ru.qaforge.core.AbstractPage;
import ru.qaforge.core.PlaywrightPageFactory;
import ru.qaforge.element.Button;
import ru.qaforge.element.Div;
import ru.qaforge.element.FileInput;
import ru.qaforge.element.Input;
import ru.qaforge.element.Select;
import ru.qaforge.element.TextArea;

import java.nio.file.Path;

@PageObject(name = "Кабинет покупателя QA Forge")
public class BuyerCabinetPage extends AbstractPage {

    @FindByTestId("buyer-cabinet")
    @ElementTitle("Раздел кабинета покупателя")
    @Required
    public Div cabinet;

    @FindByTestId("property-type")
    @ElementTitle("Список типов недвижимости")
    public Select propertyType;

    @FindByTestId("property-address")
    @ElementTitle("Поле адреса недвижимости")
    public Input propertyAddress;

    @FindByTestId("property-description")
    @ElementTitle("Поле описания недвижимости")
    public TextArea propertyDescription;

    @FindByTestId("requested-amount")
    @ElementTitle("Поле суммы кредита")
    public Input requestedAmount;

    @FindByTestId("term-years")
    @ElementTitle("Поле срока кредита")
    public Input termYears;

    @FindByTestId("submit-application")
    @ElementTitle("Кнопка подачи заявки")
    public Button submitApplication;

    @FindByTestId("buyer-status-message")
    @ElementTitle("Сообщение кабинета покупателя")
    public Div statusMessage;

    @FindByTestId("refresh-buyer-applications")
    @ElementTitle("Кнопка обновления заявок")
    public Button refreshApplications;

    @FindByTestId("buyer-applications")
    @ElementTitle("Список заявок покупателя")
    public Div applications;

    @FindByTestId("buyer-application-details")
    @ElementTitle("Детали выбранной заявки")
    public Div applicationDetails;

    @FindByTestId("document-type")
    @ElementTitle("Список типов документов")
    public Select documentType;

    @FindByTestId("document-file")
    @ElementTitle("Поле выбора файла документа")
    public FileInput documentFile;

    @FindByTestId("upload-document")
    @ElementTitle("Кнопка загрузки документа")
    public Button uploadDocumentButton;

    @Step("Открываю кабинет покупателя QA Forge")
    public BuyerCabinetPage open() {
        LoginPage loginPage = PlaywrightPageFactory.create(page, LoginPage.class);
        loginPage.open().login(TestConfigProvider.get().buyerUsername(), TestConfigProvider.get().buyerPassword());
        cabinet.assertIsVisible();
        return this;
    }

    @Step("Заполняю и отправляю форму заявки: тип={0}, адрес={1}, сумма={2}, срок={3}")
    public BuyerCabinetPage submitNewApplication(String type, String address, String description,
                                              String amount, String years) {
        propertyType.selectByValue(type);
        propertyAddress.fill(address);
        propertyDescription.fill(description);
        requestedAmount.fill(amount);
        termYears.fill(years);
        submitApplication.clickButton();
        return this;
    }

    @Step("Обновляю список заявок покупателя")
    public BuyerCabinetPage refreshApplications() {
        refreshApplications.clickButton();
        return this;
    }

    @Step("Открываю заявку #{0} в кабинете покупателя")
    public BuyerCabinetPage openApplication(int applicationId) {
        getByTestId("buyer-select-application-" + applicationId).click();
        PlaywrightAssertions.assertThat(getByTestId("buyer-application-details-" + applicationId)).isVisible();
        return this;
    }

    @Step("Загружаю документ типа {0} из файла {1}")
    public BuyerCabinetPage uploadDocument(String docType, Path file) {
        documentType.selectByValue(docType);
        documentFile.setInputFiles(file);
        uploadDocumentButton.clickButton();
        return this;
    }

    public Locator applicationCard(int applicationId) {
        return getByTestId("buyer-application-" + applicationId);
    }

    public Locator applicationStatus(int applicationId) {
        return getByTestId("buyer-application-status-" + applicationId);
    }

    public Locator detailStatus() {
        return getByTestId("buyer-detail-status");
    }

    public Locator requiredDocuments() {
        return getByTestId("buyer-required-documents");
    }

    public Locator uploadedDocuments() {
        return getByTestId("buyer-uploaded-documents");
    }
}
