package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Button;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.element.Link;

@PageObject(name = "Responsive Layout")
public class ResponsiveLayoutPage extends BasePage<ResponsiveLayoutPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//button[@id='menu-toggle']")
    @ElementTitle("Кнопка мобильного меню")
    public Button menuToggle;

    @FindByXpath("//nav[@id='site-nav']")
    @ElementTitle("Навигация")
    public Div siteNav;

    @FindByXpath("//nav[@id='site-nav']//a[@href='#home']")
    @ElementTitle("Ссылка Home")
    public Link homeLink;

    @FindByXpath("//p[@id='nav-result']")
    @ElementTitle("Результат клика по меню")
    public Div navResult;

    @Override
    protected String path() {
        return "/responsive";
    }

    

    @Step("Открываю мобильное меню")
    public ResponsiveLayoutPage toggleMenu() {
        menuToggle.clickButton();
        return this;
    }

    @Step("Проверяю, что меню открыто")
    public ResponsiveLayoutPage assertMenuVisible() {
        siteNav.assertIsVisible();
        return this;
    }

    @Step("Нажимаю в меню пункт Home")
    public ResponsiveLayoutPage clickHome() {
        homeLink.click();
        return this;
    }

    @Step("Проверяю, что результат содержит '{0}'")
    public ResponsiveLayoutPage assertNavResultContains(String expected) {
        navResult.assertContainsText(expected);
        return this;
    }
}
