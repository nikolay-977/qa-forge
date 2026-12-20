package bankforge.api;

import com.microsoft.playwright.Playwright;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.qaforge.api.ApiClient;
import ru.qaforge.api.ApiRequest;
import ru.qaforge.api.ApiResponse;
import ru.qaforge.config.TestConfig;
import ru.qaforge.config.TestConfigProvider;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static io.qameta.allure.model.Parameter.Mode.MASKED;

public final class QaForgeClient implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(QaForgeClient.class);

    private final TestConfig config = TestConfigProvider.get();
    private final ApiClient api;
    private final Map<String, String> tokens = new ConcurrentHashMap<>();

    public QaForgeClient(Playwright playwright) {
        log.info("Создаю API-клиент QA Forge: {}", config.qaforgeUrl());
        this.api = ApiClient.create(playwright, config.qaforgeUrl(),
                config.apiTimeoutMs(), config.apiMaxAttempts());
    }

    public ApiClient api() {
        return api;
    }

    @Step("POST /api/auth/login (логин '{0}')")
    public ApiResponse login(String username, @Param(mode = MASKED) String password) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("username", username);
        body.put("password", password);
        return api.post("/api/auth/login").bodyMasked(body).send();
    }

    private String token(String role) {
        return tokens.computeIfAbsent(role, key -> {
            String username;
            String password;
            switch (key) {
                case "BUYER" -> {
                    username = config.buyerUsername();
                    password = config.buyerPassword();
                }
                case "SELLER" -> {
                    username = config.sellerUsername();
                    password = config.sellerPassword();
                }
                case "MANAGER" -> {
                    username = config.managerUsername();
                    password = config.managerPassword();
                }
                default -> throw new IllegalArgumentException("Неизвестная роль: " + key);
            }
            ApiResponse response = login(username, password).assertStatus(200);
            String value = response.jsonString("token");
            log.info("Получен токен для роли {}", key);
            return value;
        });
    }

    private ApiRequest buyerRequest(String method, String path) {
        return api.request(method, path).headerMasked("Authorization", "Bearer " + token("BUYER"));
    }

    private ApiRequest sellerRequest(String method, String path) {
        return api.request(method, path).headerMasked("Authorization", "Bearer " + token("SELLER"));
    }

    private ApiRequest managerRequest(String method, String path) {
        return api.request(method, path).headerMasked("Authorization", "Bearer " + token("MANAGER"));
    }

    @Step("GET /api/health")
    public ApiResponse health() {
        return api.get("/api/health").send();
    }

    @Step("GET /api/buyer/buyers/{0}")
    public ApiResponse getBuyer(long buyerId) {
        return buyerRequest("GET", "/api/buyer/buyers/" + buyerId).send();
    }

    @Step("GET /api/buyer/applications")
    public ApiResponse listBuyerApplications() {
        return buyerRequest("GET", "/api/buyer/applications").send();
    }

    @Step("POST /api/buyer/applications ({0})")
    public ApiResponse createApplication(String propertyType, String address, String description,
                                         BigDecimal amount, int termYears) {
        log.info("POST /api/buyer/applications type={} amount={}", propertyType, amount);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("buyerId", 1);
        body.put("propertyType", propertyType);
        body.put("propertyAddress", address);
        body.put("propertyDescription", description);
        body.put("requestedAmount", amount);
        body.put("termYears", termYears);
        return buyerRequest("POST", "/api/buyer/applications").body(body).send();
    }

    @Step("GET /api/buyer/applications/{0}")
    public ApiResponse getApplication(long applicationId) {
        return buyerRequest("GET", "/api/buyer/applications/" + applicationId).send();
    }

    @Step("GET /api/buyer/applications/{0}/documents")
    public ApiResponse listDocuments(long applicationId) {
        return buyerRequest("GET", "/api/buyer/applications/" + applicationId + "/documents").send();
    }

    @Step("POST /api/buyer/applications/{0}/documents ({1})")
    public ApiResponse uploadDocument(long applicationId, String docType, String fileName, String content) {
        log.info("POST /api/buyer/applications/{}/documents type={}", applicationId, docType);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("docType", docType);
        body.put("fileName", fileName);
        body.put("content", content);
        return buyerRequest("POST", "/api/buyer/applications/" + applicationId + "/documents").body(body).send();
    }

    @Step("POST /api/manager/applications/{0}/request-documents")
    public ApiResponse requestDocuments(long applicationId, List<String> documents, String comment) {
        log.info("POST /api/manager/applications/{}/request-documents", applicationId);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("documents", documents);
        body.put("comment", comment);
        return managerRequest("POST", "/api/manager/applications/" + applicationId + "/request-documents")
                .body(body).send();
    }

    @Step("POST /api/manager/applications/{0}/preliminary-approval")
    public ApiResponse approvePreliminary(long applicationId, BigDecimal approvedLimit, String comment) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("approvedLimit", approvedLimit);
        body.put("comment", comment);
        return managerRequest("POST", "/api/manager/applications/" + applicationId + "/preliminary-approval")
                .body(body).send();
    }

    @Step("POST /api/manager/applications/{0}/check-participants")
    public ApiResponse checkParticipants(long applicationId) {
        return managerRequest("POST", "/api/manager/applications/" + applicationId + "/check-participants").send();
    }

    @Step("POST /api/manager/applications/{0}/legal-check")
    public ApiResponse legalCheck(long applicationId) {
        return managerRequest("POST", "/api/manager/applications/" + applicationId + "/legal-check").send();
    }

    @Step("POST /api/manager/applications/{0}/final-approval")
    public ApiResponse approveFinal(long applicationId, BigDecimal approvedLimit, String comment) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("approvedLimit", approvedLimit);
        body.put("comment", comment);
        return managerRequest("POST", "/api/manager/applications/" + applicationId + "/final-approval")
                .body(body).send();
    }

    @Step("POST /api/manager/applications/{0}/create-deal")
    public ApiResponse createDeal(long applicationId, long sellerId, String cadastralNumber, BigDecimal amount) {
        log.info("POST /api/manager/applications/{}/create-deal sellerId={}", applicationId, sellerId);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("sellerId", sellerId);
        body.put("cadastralNumber", cadastralNumber);
        body.put("dealAmount", amount);
        return managerRequest("POST", "/api/manager/applications/" + applicationId + "/create-deal")
                .body(body).send();
    }

    @Step("GET /api/manager/applications/{0}/documents")
    public ApiResponse listManagerDocuments(long applicationId) {
        return managerRequest("GET", "/api/manager/applications/" + applicationId + "/documents").send();
    }

    @Step("GET /api/manager/applications/{0}/documents/{1}/download?source={2}")
    public ApiResponse downloadManagerDocument(long applicationId, long documentId, String source) {
        return managerRequest("GET", "/api/manager/applications/" + applicationId
                + "/documents/" + documentId + "/download")
                .query("source", source)
                .send();
    }

    @Step("GET /api/seller/sellers/{0}")
    public ApiResponse getSeller(long sellerId) {
        return sellerRequest("GET", "/api/seller/sellers/" + sellerId).send();
    }

    @Step("GET /api/seller/deals")
    public ApiResponse listSellerDeals(long sellerId) {
        return sellerRequest("GET", "/api/seller/deals").query("sellerId", sellerId).send();
    }

    @Step("GET /api/seller/deals/{0}")
    public ApiResponse getSellerDeal(long dealId) {
        return sellerRequest("GET", "/api/seller/deals/" + dealId).send();
    }

    @Step("POST /api/seller/deals/{0}/accept")
    public ApiResponse acceptDeal(long dealId) {
        log.info("POST /api/seller/deals/{}/accept", dealId);
        return sellerRequest("POST", "/api/seller/deals/" + dealId + "/accept").send();
    }

    @Step("GET /api/seller/deals/{0}/documents")
    public ApiResponse listSellerDocuments(long dealId) {
        return sellerRequest("GET", "/api/seller/deals/" + dealId + "/documents").send();
    }

    @Step("POST /api/seller/deals/{0}/documents ({1})")
    public ApiResponse uploadSellerDocument(long dealId, String docType, String fileName, String content) {
        log.info("POST /api/seller/deals/{}/documents type={}", dealId, docType);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("docType", docType);
        body.put("fileName", fileName);
        body.put("content", content);
        return sellerRequest("POST", "/api/seller/deals/" + dealId + "/documents").body(body).send();
    }

    @Step("GET /api/manager/managers/{0}")
    public ApiResponse getManager(long managerId) {
        return managerRequest("GET", "/api/manager/managers/" + managerId).send();
    }

    @Step("GET /api/manager/applications")
    public ApiResponse listManagerApplications() {
        return managerRequest("GET", "/api/manager/applications").send();
    }

    @Step("GET /api/manager/applications/{0}")
    public ApiResponse getManagerApplication(long applicationId) {
        return managerRequest("GET", "/api/manager/applications/" + applicationId).send();
    }

    @Step("GET /api/manager/deals")
    public ApiResponse listManagerDeals() {
        return managerRequest("GET", "/api/manager/deals").send();
    }

    @Step("GET /api/manager/deals/{0}")
    public ApiResponse getManagerDeal(long dealId) {
        return managerRequest("GET", "/api/manager/deals/" + dealId).send();
    }

    @Step("POST /api/manager/deals/{0}/execute")
    public ApiResponse executeDeal(long dealId) {
        return managerRequest("POST", "/api/manager/deals/" + dealId + "/execute").send();
    }

    @Step("POST /api/manager/deals/{0}/funds-to-buyer")
    public ApiResponse fundsToBuyer(long dealId) {
        return managerRequest("POST", "/api/manager/deals/" + dealId + "/funds-to-buyer").send();
    }

    @Step("POST /api/manager/deals/{0}/register-right")
    public ApiResponse registerRight(long dealId) {
        return managerRequest("POST", "/api/manager/deals/" + dealId + "/register-right").send();
    }

    @Step("POST /api/manager/deals/{0}/funds-to-seller")
    public ApiResponse fundsToSeller(long dealId) {
        return managerRequest("POST", "/api/manager/deals/" + dealId + "/funds-to-seller").send();
    }

    @Step("POST /api/scoring/evaluate")
    public ApiResponse evaluateScoring(BigDecimal monthlyIncome, BigDecimal requestedAmount,
                                       String propertyType, int termYears, int age) {
        log.info("POST /api/scoring/evaluate income={} amount={}", monthlyIncome, requestedAmount);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("monthlyIncome", monthlyIncome);
        body.put("requestedAmount", requestedAmount);
        body.put("propertyType", propertyType);
        body.put("termYears", termYears);
        body.put("age", age);
        return api.post("/api/scoring/evaluate").body(body).send();
    }

    @Step("GET /api/scoring/health")
    public ApiResponse scoringHealth() {
        return api.get("/api/scoring/health").send();
    }

    @Override
    @Step("Закрываю API-клиент QA Forge")
    public void close() {
        api.close();
    }
}
