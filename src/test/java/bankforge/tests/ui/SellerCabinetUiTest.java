package bankforge.tests.ui;

import com.microsoft.playwright.assertions.PlaywrightAssertions;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import bankforge.pages.SellerCabinetPage;
import bankforge.support.QaForgeWorkflow;
import ru.qaforge.core.PlaywrightPageFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

@Epic("QA Forge UI")
@Feature("Кабинет продавца")
class SellerCabinetUiTest extends BaseQaForgeUiTest {

    private SellerCabinetPage sellerPage;

    @BeforeEach
    void precondition() {
        sellerPage = PlaywrightPageFactory.create(page, SellerCabinetPage.class);
        sellerPage.open();
    }

    @Test
    @DisplayName("Приглашение по сделке отображается в кабинете продавца")
    @Story("Список приглашений")
    @Severity(SeverityLevel.BLOCKER)
    void invitedDealIsShown() {
        String address = "г. Москва, ул. Продавцовая, д. " + (System.nanoTime() % 1000);
        long dealId = QaForgeWorkflow.createDealInvitedToSeller(api, "APARTMENT", address,
                new BigDecimal("5500000"));

        sellerPage.refreshDealsList();

        PlaywrightAssertions.assertThat(sellerPage.dealCard(dealId)).isVisible();
        PlaywrightAssertions.assertThat(sellerPage.dealCard(dealId)).containsText(address);
        PlaywrightAssertions.assertThat(sellerPage.dealStatus(dealId)).hasText("SELLER_INVITED");
    }

    @Test
    @DisplayName("Продавец принимает приглашение через UI, статус сделки меняется на SELLER_ACCEPTED")
    @Story("Принятие приглашения")
    @Severity(SeverityLevel.BLOCKER)
    void acceptDealThroughUi() {
        String address = "Московская обл., уч. " + (System.nanoTime() % 1000);
        long dealId = QaForgeWorkflow.createDealInvitedToSeller(api, "LAND", address,
                new BigDecimal("1800000"));

        sellerPage.refreshDealsList();
        PlaywrightAssertions.assertThat(sellerPage.dealCard(dealId)).isVisible();
        sellerPage.acceptDeal(dealId);

        sellerPage.statusMessage.assertContainsText("Приглашение по сделке #" + dealId + " принято");
        PlaywrightAssertions.assertThat(sellerPage.dealStatus(dealId)).hasText("SELLER_ACCEPTED");
    }
    @Test
    @DisplayName("Продавец открывает сделку и загружает документ через UI")
    @Story("Загрузка документов продавцом")
    @Severity(SeverityLevel.BLOCKER)
    void uploadSellerDocumentThroughUi(@TempDir Path tempDir) throws IOException {
        String address = "Тверская обл., уч. продавца " + (System.nanoTime() % 1000);
        long dealId = QaForgeWorkflow.createDealInvitedToSeller(api, "LAND", address,
                new BigDecimal("2200000"));

        sellerPage.refreshDealsList();
        PlaywrightAssertions.assertThat(sellerPage.dealCard(dealId)).isVisible();
        sellerPage.openDeal(dealId);
        PlaywrightAssertions.assertThat(sellerPage.detailStatus()).hasText("SELLER_INVITED");

        Path file = tempDir.resolve("egrn.txt");
        Files.writeString(file, "Выписка ЕГРН продавца");
        sellerPage.uploadDocument("EGRN", file);

        sellerPage.statusMessage.assertContainsText("Документ EGRN загружен");
        PlaywrightAssertions.assertThat(sellerPage.uploadedDocuments())
                .containsText("EGRN: egrn.txt");

        api.listSellerDocuments(dealId)
                .assertStatus(200)
                .assertJsonArraySize(1)
                .assertJsonArrayFieldContains("fileName", "egrn.txt");
    }

    @Test
    @DisplayName("Загрузка документа продавцом без выбора файла показывает ошибку")
    @Story("Валидация формы загрузки продавца")
    @Severity(SeverityLevel.NORMAL)
    void sellerUploadWithoutFileShowsError() {
        long dealId = QaForgeWorkflow.createDealInvitedToSeller(api, "APARTMENT",
                "г. Москва, ул. Безфайловая продавца, д. " + (System.nanoTime() % 1000),
                new BigDecimal("3300000"));

        sellerPage.refreshDealsList();
        PlaywrightAssertions.assertThat(sellerPage.dealCard(dealId)).isVisible();
        sellerPage.openDeal(dealId);
        sellerPage.uploadDocumentButton.clickButton();

        sellerPage.statusMessage.assertContainsText("Выберите файл документа");
    }
}
