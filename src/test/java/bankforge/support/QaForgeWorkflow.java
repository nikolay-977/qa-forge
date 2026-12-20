package bankforge.support;

import bankforge.api.QaForgeClient;

import java.math.BigDecimal;
import java.util.List;

public final class QaForgeWorkflow {

    public static final List<String> ALL_DOCUMENTS =
            List.of("PASSPORT", "INN", "INCOME", "EGRN", "DKP");

    public record FinishedDeal(long applicationId, long dealId) {
    }

    private QaForgeWorkflow() {
    }

    public static int createApplication(QaForgeClient client, String propertyType, String address, BigDecimal amount) {
        return client.createApplication(propertyType, address, "Автотестовая заявка", amount, 20)
                .assertStatus(201)
                .assertJsonPath("status", "SUBMITTED")
                .jsonInt("id");
    }

    public static int createApplicationWithDocuments(QaForgeClient client, String propertyType,
                                                     String address, BigDecimal amount) {
        int applicationId = createApplication(client, propertyType, address, amount);
        client.requestDocuments(applicationId, ALL_DOCUMENTS, "Загрузите пакет документов")
                .assertStatus(200)
                .assertJsonPath("status", "DOCUMENTS_REQUESTED");
        for (String docType : ALL_DOCUMENTS) {
            client.uploadDocument(applicationId, docType, docType.toLowerCase() + ".pdf", "demo-" + docType)
                    .assertStatus(200);
        }
        client.getApplication(applicationId)
                .assertStatus(200)
                .assertJsonPath("status", "DOCUMENTS_UPLOADED")
                .assertJsonArraySize("documents", ALL_DOCUMENTS.size());
        return applicationId;
    }

    public static int createFinalApprovedApplication(QaForgeClient client, String propertyType,
                                                     String address, BigDecimal amount) {
        int applicationId = createApplicationWithDocuments(client, propertyType, address, amount);
        client.approvePreliminary(applicationId, amount, "Предварительное одобрение").assertStatus(200)
                .assertJsonPath("status", "PRELIMINARY_APPROVED");
        client.checkParticipants(applicationId).assertStatus(200)
                .assertJsonPath("status", "PARTICIPANTS_CHECKED");
        client.legalCheck(applicationId).assertStatus(200)
                .assertJsonPath("status", "LEGAL_CHECKED");
        client.approveFinal(applicationId, amount, "Финальное одобрение").assertStatus(200)
                .assertJsonPath("status", "FINAL_APPROVED");
        return applicationId;
    }

    public static long createDealInvitedToSeller(QaForgeClient client, String propertyType,
                                                 String address, BigDecimal amount) {
        int applicationId = createFinalApprovedApplication(client, propertyType, address, amount);
        return createDealForApplication(client, applicationId, amount);
    }

    public static long createDealForApplication(QaForgeClient client, int applicationId, BigDecimal amount) {
        return client.createDeal(applicationId, 1, "77:01:" + System.nanoTime() % 1_000_000, amount)
                .assertStatus(200)
                .assertJsonPath("status", "SELLER_INVITED")
                .jsonInt("id");
    }

    public static FinishedDeal completeFullFlow(QaForgeClient client, String propertyType,
                                                String address, BigDecimal amount) {
        int applicationId = createFinalApprovedApplication(client, propertyType, address, amount);
        long dealId = client.createDeal(applicationId, 1, "77:01:" + System.nanoTime() % 1_000_000, amount)
                .assertStatus(200)
                .assertJsonPath("status", "SELLER_INVITED")
                .jsonInt("id");
        client.acceptDeal(dealId).assertStatus(200)
                .assertJsonPath("status", "SELLER_ACCEPTED");
        client.executeDeal(dealId).assertStatus(200)
                .assertJsonPath("status", "DEAL_EXECUTED");
        client.fundsToBuyer(dealId).assertStatus(200)
                .assertJsonPath("status", "FUNDS_SENT_TO_BUYER");
        client.registerRight(dealId).assertStatus(200)
                .assertJsonPath("status", "RIGHT_REGISTERED");
        client.fundsToSeller(dealId).assertStatus(200)
                .assertJsonPath("status", "COMPLETED");
        client.getApplication(applicationId).assertStatus(200)
                .assertJsonPath("status", "COMPLETED")
                .assertJsonPath("deal.status", "COMPLETED");
        return new FinishedDeal(applicationId, dealId);
    }
}
