package bankforge.tests.demo;

import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import bankforge.pages.BuyerCabinetPage;
import bankforge.tests.ui.BaseQaForgeUiTest;
import ru.qaforge.core.PlaywrightPageFactory;

@EnabledIfSystemProperty(named = "defect.demo", matches = "true")
@Tag("defect-demo")
@Epic("QA Forge — демонстрация дефектов")
@Feature("UI: вложения при падении")
class DefectDemoUiTest extends BaseQaForgeUiTest {

    private BuyerCabinetPage buyerPage;

    @BeforeEach
    void precondition() {
        buyerPage = PlaywrightPageFactory.create(page, BuyerCabinetPage.class);
        buyerPage.open();
    }

    @Test
    @DisplayName("ДЕМО ДЕФЕКТА UI: после подачи заявка сразу в статусе PRELIMINARY_APPROVED")
    @Description("Намеренно падающий кейс для демонстрации вложений Allure: "
            + "ссылка на страницу с дефектом, скриншот, видео, Playwright trace, "
            + "инструкция по открытию trace и лог теста.")
    @Story("Кабинет покупателя")
    @Severity(SeverityLevel.CRITICAL)
    void submittedApplicationShouldShowPreliminaryApproved() {
        String address = "г. Москва, ул. Демо-дефекта UI, д. " + (System.nanoTime() % 1000);
        buyerPage.submitNewApplication("APARTMENT", address, "Демонстрация дефекта UI", "5000000", "20");
        buyerPage.statusMessage.assertContainsText("подана");

        PlaywrightAssertions.assertThat(buyerPage.detailStatus())
                .hasText("PRELIMINARY_APPROVED", new LocatorAssertions.HasTextOptions().setTimeout(3000));
    }
}
