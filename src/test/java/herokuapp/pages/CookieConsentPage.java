package herokuapp.pages;

import ru.qaforge.annotation.Required;

import io.qameta.allure.Step;
import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByXpath;
import ru.qaforge.annotation.PageObject;
import ru.qaforge.element.Button;
import ru.qaforge.element.Div;

@PageObject(name = "Cookie Consent")
public class CookieConsentPage extends BasePage<CookieConsentPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//*[@id='accept-all']")
    @Required
    @ElementTitle("Кнопка Accept all")
    public Button acceptAll;

    @FindByXpath("//*[@id='customize']")
    @Required
    @ElementTitle("Кнопка Customize")
    public Button customize;

    @FindByXpath("//*[@id='cookie-settings']")
    @ElementTitle("Настройки cookie")
    public Div cookieSettings;

    @Override
    protected String path() {
        return "/cookie_consent";
    }

    

    @Step("Нажимаю «Customize»")
    public CookieConsentPage clickCustomize() {
        customize.clickButton();
        return this;
    }

    @Step("Проверяю, что открылись настройки cookie")
    public CookieConsentPage assertSettingsVisible() {
        cookieSettings.assertIsVisible();
        return this;
    }
}
