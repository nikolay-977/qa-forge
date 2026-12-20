package ru.qaforge.config;

import org.aeonbits.owner.Config;

public interface TestConfig extends Config {

    @Key("stand")
    @DefaultValue("test")
    String stand();

    @Key("browser")
    @DefaultValue("chromium")
    String browser();

    @Key("browser.headless")
    @DefaultValue("true")
    boolean headless();

    @Key("viewport.width")
    @DefaultValue("1280")
    int viewportWidth();

    @Key("viewport.height")
    @DefaultValue("800")
    int viewportHeight();

    @Key("timeout.assertion.ms")
    @DefaultValue("15000")
    long assertionTimeoutMs();

    @Key("timeout.default.ms")
    @DefaultValue("15000")
    double defaultTimeoutMs();

    @Key("timeout.navigation.ms")
    @DefaultValue("30000")
    double navigationTimeoutMs();

    @Key("api.timeout.ms")
    @DefaultValue("10000")
    double apiTimeoutMs();

    @Key("api.requests.max.attempts")
    @DefaultValue("6")
    int apiMaxAttempts();

    @Key("artifacts.video.enabled")
    @DefaultValue("true")
    boolean videoEnabled();

    @Key("artifacts.trace.enabled")
    @DefaultValue("true")
    boolean traceEnabled();

    @Key("artifacts.dir")
    @DefaultValue("target/test-artifacts")
    String artifactsDir();

    @Key("herokuapp.url")
    String herokuappUrl();

    @Key("saucedemo.url")
    String saucedemoUrl();

    @Key("restfulbooker.url")
    String restfulBookerUrl();

    @Key("jsonplaceholder.url")
    String jsonPlaceholderUrl();

    @Key("herokuapp.basic.username")
    String herokuappBasicUsername();

    @Key("herokuapp.basic.password")
    String herokuappBasicPassword();

    @Key("herokuapp.login.username")
    String herokuappLoginUsername();

    @Key("herokuapp.login.password")
    String herokuappLoginPassword();

    @Key("restfulbooker.username")
    String restfulBookerUsername();

    @Key("restfulbooker.password")
    String restfulBookerPassword();

    @Key("restfulbooker.invalid.username")
    String restfulBookerInvalidUsername();

    @Key("restfulbooker.invalid.password")
    String restfulBookerInvalidPassword();

    @Key("saucedemo.standard.username")
    String saucedemoStandardUsername();

    @Key("saucedemo.standard.password")
    String saucedemoStandardPassword();

    @Key("saucedemo.locked.username")
    String saucedemoLockedUsername();

    @Key("saucedemo.locked.password")
    String saucedemoLockedPassword();

    @Key("bankforge.url")
    @DefaultValue("http://localhost:8080")
    String qaforgeUrl();

    @Key("bankforge.buyer.username")
    @DefaultValue("buyer")
    String buyerUsername();

    @Key("bankforge.buyer.password")
    @DefaultValue("buyer123")
    String buyerPassword();

    @Key("bankforge.seller.username")
    @DefaultValue("seller")
    String sellerUsername();

    @Key("bankforge.seller.password")
    @DefaultValue("seller123")
    String sellerPassword();

    @Key("bankforge.manager.username")
    @DefaultValue("manager")
    String managerUsername();

    @Key("bankforge.manager.password")
    @DefaultValue("manager123")
    String managerPassword();
}
