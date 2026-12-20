package herokuapp.pages;

import ru.qaforge.annotation.Required;

import io.qameta.allure.Step;
import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByXpath;
import ru.qaforge.annotation.PageObject;
import ru.qaforge.element.Div;
import ru.qaforge.element.Link;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@PageObject(name = "Redirect Link")
public class RedirectLinkPage extends BasePage<RedirectLinkPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//a[@id='redirect']")
    @Required
    @ElementTitle("Ссылка редиректа")
    public Link redirectLink;

    @Override
    protected String path() {
        return "/redirector";
    }

    

    @Step("Перехожу по ссылке редиректа")
    public RedirectLinkPage clickRedirect() {
        redirectLink.click();
        return this;
    }

    @Step("Проверяю, что выполнен редирект на страницу Status Codes")
    public RedirectLinkPage assertRedirectedToStatusCodes() {
        assertThat(page).hasURL(Pattern.compile(".*/status_codes"));
        return this;
    }
}
