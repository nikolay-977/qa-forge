package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Div;

@PageObject(name = "Infinite Scroll")
public class InfiniteScrollPage extends BasePage<InfiniteScrollPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//div[@class='jscroll-added']")
    @ElementTitle("Загруженный блок контента")
    public Div loadedBlocks;

    @FindByXpath("//div[contains(@class,'scroll')]")
    @ElementTitle("Область бесконечной прокрутки")
    public Div scrollArea;

    @FindByXpath("//div[contains(concat(' ', normalize-space(@class), ' '), ' scroll ')]")
    @ElementTitle("Область бесконечной прокрутки")
    public Div scrollContainer;

    @Override
    protected String path() {
        return "/infinite_scroll";
    }

    

    @Step("Прокручиваю область вниз")
    public InfiniteScrollPage scrollToBottom() {
        scrollContainer.getLocator().evaluate("el => el.scrollTop = el.scrollHeight");
        return this;
    }

    @Step("Проверяю, что загружено более одного блока контента")
    public InfiniteScrollPage assertMoreBlocksLoaded() {
        scrollContainer.getLocator().evaluate("el => el.scrollTop = el.scrollHeight");
        loadedBlocks.assertNotHasCount(1);
        return this;
    }
}
