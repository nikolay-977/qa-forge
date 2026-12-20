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
import ru.qaforge.element.Select;

import java.nio.file.Path;

@PageObject(name = "Кабинет продавца QA Forge")
public class SellerCabinetPage extends AbstractPage {

    @FindByTestId("seller-cabinet")
    @ElementTitle("Раздел кабинета продавца")
    @Required
    public Div cabinet;

    @FindByTestId("refresh-seller-deals")
    @ElementTitle("Кнопка обновления сделок продавца")
    public Button refreshDeals;

    @FindByTestId("seller-status-message")
    @ElementTitle("Сообщение кабинета продавца")
    public Div statusMessage;

    @FindByTestId("seller-deals")
    @ElementTitle("Список приглашений продавца")
    public Div deals;

    @FindByTestId("seller-deal-details")
    @ElementTitle("Детали выбранной сделки")
    public Div dealDetails;

    @FindByTestId("seller-document-type")
    @ElementTitle("Список типов документов продавца")
    public Select documentType;

    @FindByTestId("seller-document-file")
    @ElementTitle("Поле выбора файла документа продавца")
    public FileInput documentFile;

    @FindByTestId("seller-upload-document")
    @ElementTitle("Кнопка загрузки документа продавца")
    public Button uploadDocumentButton;

    @Step("Открываю кабинет продавца QA Forge")
    public SellerCabinetPage open() {
        LoginPage loginPage = PlaywrightPageFactory.create(page, LoginPage.class);
        loginPage.open().login(TestConfigProvider.get().sellerUsername(), TestConfigProvider.get().sellerPassword());
        cabinet.assertIsVisible();
        return this;
    }

    @Step("Обновляю список приглашений продавца")
    public SellerCabinetPage refreshDealsList() {
        refreshDeals.clickButton();
        return this;
    }

    @Step("Открываю сделку #{0} в кабинете продавца")
    public SellerCabinetPage openDeal(long dealId) {
        getByTestId("seller-select-deal-" + dealId).click();
        PlaywrightAssertions.assertThat(getByTestId("seller-deal-details-" + dealId)).isVisible();
        return this;
    }

    @Step("Продавец принимает приглашение по сделке #{0}")
    public SellerCabinetPage acceptDeal(long dealId) {
        getByTestId("seller-accept-deal-" + dealId).click();
        return this;
    }

    @Step("Загружаю документ продавца типа {0} из файла {1}")
    public SellerCabinetPage uploadDocument(String docType, Path file) {
        documentType.selectByValue(docType);
        documentFile.setInputFiles(file);
        uploadDocumentButton.clickButton();
        return this;
    }

    public Locator dealCard(long dealId) {
        return getByTestId("seller-deal-" + dealId);
    }

    public Locator dealStatus(long dealId) {
        return getByTestId("seller-deal-status-" + dealId);
    }

    public Locator detailStatus() {
        return getByTestId("seller-detail-status");
    }

    public Locator uploadedDocuments() {
        return getByTestId("seller-uploaded-documents");
    }

    public Locator documentItem(long documentId) {
        return getByTestId("seller-document-" + documentId);
    }
}
