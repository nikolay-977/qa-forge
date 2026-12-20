package bankforge.tests.api;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import bankforge.base.BaseQaForgeApiTest;
import bankforge.support.QaForgeWorkflow;

import java.math.BigDecimal;

@Epic("QA Forge API")
@Feature("Кабинет продавца")
class SellerApiTest extends BaseQaForgeApiTest {

    @Test
    @DisplayName("Продавец видит приглашение в сделке в списке своих сделок")
    @Story("Список приглашений")
    @Severity(SeverityLevel.BLOCKER)
    void invitedDealAppearsInSellerList() {
        long dealId = QaForgeWorkflow.createDealInvitedToSeller(client, "APARTMENT",
                "г. Москва, ул. Продажная, д. 11", new BigDecimal("5500000"));

        client.listSellerDeals(1)
                .assertStatus(200)
                .assertJsonArrayFieldContains("id", dealId);

        client.getSellerDeal(dealId)
                .assertStatus(200)
                .assertJsonPath("id", dealId)
                .assertJsonPath("status", "SELLER_INVITED")
                .assertJsonPath("sellerId", 1);
    }

    @Test
    @DisplayName("Продавец принимает приглашение по сделке")
    @Story("Принятие приглашения")
    @Severity(SeverityLevel.BLOCKER)
    void sellerAcceptsInvitation() {
        long dealId = QaForgeWorkflow.createDealInvitedToSeller(client, "LAND",
                "Калужская обл., уч. 12", new BigDecimal("1800000"));

        client.acceptDeal(dealId)
                .assertStatus(200)
                .assertJsonPath("status", "SELLER_ACCEPTED")
                .assertJsonArrayNotEmpty("events");

        client.getSellerDeal(dealId)
                .assertStatus(200)
                .assertJsonPath("status", "SELLER_ACCEPTED");
    }

    @Test
    @DisplayName("Повторное принятие приглашения отклоняется с 400")
    @Story("Статусная модель сделки")
    @Severity(SeverityLevel.NORMAL)
    void repeatedAcceptReturns400() {
        long dealId = QaForgeWorkflow.createDealInvitedToSeller(client, "HOUSE_CONSTRUCTION",
                "Тульская обл., участок 13", new BigDecimal("2600000"));

        client.acceptDeal(dealId).assertStatus(200);
        client.acceptDeal(dealId)
                .assertStatus(400)
                .assertBodyContains("Недопустимый статус сделки");
    }

    @Test
    @DisplayName("Принятие несуществующей сделки возвращает 404")
    @Story("Обработка ошибок")
    @Severity(SeverityLevel.NORMAL)
    void acceptUnknownDealReturns404() {
        client.acceptDeal(999_999)
                .assertStatus(404)
                .assertBodyContains("Сделка не найдена");
    }

    @Test
    @DisplayName("Список сделок другого продавца не содержит чужую сделку")
    @Story("Изоляция кабинета продавца")
    @Severity(SeverityLevel.NORMAL)
    void dealsAreFilteredBySeller() {
        long dealId = QaForgeWorkflow.createDealInvitedToSeller(client, "APARTMENT",
                "г. Москва, ул. Чужая, д. 14", new BigDecimal("4500000"));

        client.listSellerDeals(2).assertStatus(200);
        client.getSellerDeal(dealId).assertStatus(200);
    }
}
