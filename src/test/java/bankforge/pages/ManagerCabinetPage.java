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

@PageObject(name = "Кабинет менеджера QA Forge")
public class ManagerCabinetPage extends AbstractPage {

    @FindByTestId("manager-cabinet")
    @ElementTitle("Раздел кабинета менеджера")
    @Required
    public Div cabinet;

    @FindByTestId("refresh-manager-applications")
    @ElementTitle("Кнопка обновления заявок менеджера")
    public Button refreshApplications;

    @FindByTestId("refresh-manager-deals")
    @ElementTitle("Кнопка обновления сделок менеджера")
    public Button refreshDeals;

    @FindByTestId("manager-status-message")
    @ElementTitle("Сообщение кабинета менеджера")
    public Div statusMessage;

    @FindByTestId("manager-applications")
    @ElementTitle("Список заявок менеджера")
    public Div applications;

    @FindByTestId("manager-application-details")
    @ElementTitle("Документы выбранной заявки")
    public Div applicationDetails;

    @FindByTestId("manager-deals")
    @ElementTitle("Список сделок менеджера")
    public Div deals;

    @Step("Открываю кабинет менеджера QA Forge")
    public ManagerCabinetPage open() {
        LoginPage loginPage = PlaywrightPageFactory.create(page, LoginPage.class);
        loginPage.open().login(TestConfigProvider.get().managerUsername(), TestConfigProvider.get().managerPassword());
        cabinet.assertIsVisible();
        return this;
    }

    @Step("Обновляю списки заявок и сделок менеджера")
    public ManagerCabinetPage refreshAll() {
        refreshApplications.clickButton();
        refreshDeals.clickButton();
        return this;
    }

    @Step("Открываю документы по заявке #{0}")
    public ManagerCabinetPage showDocuments(int applicationId) {
        getByTestId("manager-show-documents-" + applicationId).click();
        PlaywrightAssertions.assertThat(getByTestId("manager-application-documents-" + applicationId)).isVisible();
        return this;
    }

    @Step("Скачиваю документ покупателя #{0} по заявке #{1}")
    public ManagerCabinetPage downloadBuyerDocument(int applicationId, long documentId) {
        getByTestId("manager-download-buyer-document-" + documentId).click();
        return this;
    }

    @Step("Скачиваю документ продавца #{0} по заявке #{1}")
    public ManagerCabinetPage downloadSellerDocument(int applicationId, long documentId) {
        getByTestId("manager-download-seller-document-" + documentId).click();
        return this;
    }

    @Step("Запрашиваю документы по заявке #{0} с комментарием '{1}'")
    public ManagerCabinetPage requestDocuments(int applicationId, String comment) {
        getByTestId("manager-comment-" + applicationId).fill(comment);
        getByTestId("manager-request-documents-" + applicationId).click();
        return this;
    }

    @Step("Одобряю предварительный лимит {1} по заявке #{0}")
    public ManagerCabinetPage approvePreliminary(int applicationId, String limit, String comment) {
        fillLimitAndComment(applicationId, limit, comment);
        getByTestId("manager-preliminary-" + applicationId).click();
        return this;
    }

    @Step("Проверяю участников по заявке #{0}")
    public ManagerCabinetPage checkParticipants(int applicationId) {
        getByTestId("manager-check-participants-" + applicationId).click();
        return this;
    }

    @Step("Выполняю юридическую проверку по заявке #{0}")
    public ManagerCabinetPage legalCheck(int applicationId) {
        getByTestId("manager-legal-check-" + applicationId).click();
        return this;
    }

    @Step("Одобряю окончательный лимит {1} по заявке #{0}")
    public ManagerCabinetPage approveFinal(int applicationId, String limit, String comment) {
        fillLimitAndComment(applicationId, limit, comment);
        getByTestId("manager-final-approval-" + applicationId).click();
        return this;
    }

    @Step("Создаю сделку по заявке #{0}: продавец {1}, кадастровый номер {2}, сумма {3}")
    public ManagerCabinetPage createDeal(int applicationId, String sellerId, String cadastralNumber,
                                         String amount, String comment) {
        fillLimitAndComment(applicationId, amount, comment);
        getByTestId("manager-seller-id-" + applicationId).fill(sellerId);
        getByTestId("manager-cadastral-" + applicationId).fill(cadastralNumber);
        getByTestId("manager-create-deal-" + applicationId).click();
        return this;
    }

    @Step("Оформляю сделку #{0}")
    public ManagerCabinetPage executeDeal(long dealId) {
        getByTestId("manager-execute-deal-" + dealId).click();
        return this;
    }

    @Step("Перечисляю денежные средства покупателю по сделке #{0}")
    public ManagerCabinetPage fundsToBuyer(long dealId) {
        getByTestId("manager-funds-buyer-" + dealId).click();
        return this;
    }

    @Step("Регистрирую право по сделке #{0}")
    public ManagerCabinetPage registerRight(long dealId) {
        getByTestId("manager-register-right-" + dealId).click();
        return this;
    }

    @Step("Перечисляю денежные средства продавцу по сделке #{0}")
    public ManagerCabinetPage fundsToSeller(long dealId) {
        getByTestId("manager-funds-seller-" + dealId).click();
        return this;
    }

    public Locator applicationCard(int applicationId) {
        return getByTestId("manager-application-" + applicationId);
    }

    public Locator applicationStatus(int applicationId) {
        return getByTestId("manager-application-status-" + applicationId);
    }

    public Locator buyerDocuments() {
        return getByTestId("manager-buyer-documents");
    }

    public Locator sellerDocuments() {
        return getByTestId("manager-seller-documents");
    }

    public Locator buyerDocumentItem(long documentId) {
        return getByTestId("manager-buyer-document-" + documentId);
    }

    public Locator sellerDocumentItem(long documentId) {
        return getByTestId("manager-seller-document-" + documentId);
    }

    public Locator dealCard(long dealId) {
        return getByTestId("manager-deal-" + dealId);
    }

    public Locator dealStatus(long dealId) {
        return getByTestId("manager-deal-status-" + dealId);
    }

    private void fillLimitAndComment(int applicationId, String limit, String comment) {
        getByTestId("manager-limit-" + applicationId).fill(limit);
        getByTestId("manager-comment-" + applicationId).fill(comment);
    }
}
