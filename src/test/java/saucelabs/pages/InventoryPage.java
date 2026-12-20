package saucelabs.pages;

import ru.playwright.factory.element.Button;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.playwright.factory.config.TestConfigProvider;
import ru.playwright.factory.core.AbstractPage;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.core.PlaywrightPageFactory;
import ru.playwright.factory.element.Select;

@PageObject(name = "Каталог товаров")
public class InventoryPage extends AbstractPage {

    private static final Logger log = LoggerFactory.getLogger(InventoryPage.class);
    @FindByXpath("//select[@class='product_sort_container']")
    @ElementTitle("Сортировка товаров")
    public Select sortSelect;
    @FindByXpath("//div[@class='inventory_item']")
    @ElementTitle("Контейнер")
    public Div inventoryList;
    @FindByXpath("//a[@class='shopping_cart_link']")
    public Button cartLink;
    @FindByXpath("//span[@class='shopping_cart_badge']")
    @ElementTitle("Счётчик корзины")
    public Div cartBadge;
    @FindByXpath("//*[@data-test='add-to-cart-sauce-labs-backpack']")
    @ElementTitle("Кнопка Add to cart (Backpack)")
    public Button addBackpack;
    @FindByXpath("//*[@data-test='add-to-cart-sauce-labs-bike-light']")
    @ElementTitle("Кнопка Add to cart (Bike Light)")
    public Button addBikeLight;
    @FindByXpath("//*[@data-test='remove-sauce-labs-backpack']")
    @ElementTitle("Кнопка Remove (Backpack)")
    public Button removeBackpack;

    public InventoryPage open() {
        String url = TestConfigProvider.get().saucedemoUrl() + "/inventory.html";
        log.info("Открываю каталог Sauce Demo: {}", url);
        page.navigate(url);
        return this;
    }

    public int getItemCount() {
        return inventoryList.count();
    }

    public String getCartBadge() {
        return cartBadge.getText();
    }

    public InventoryPage addBackpackToCart() {
        addBackpack.clickButton();
        return this;
    }

    public InventoryPage addBikeLightToCart() {
        addBikeLight.clickButton();
        return this;
    }

    public CartPage goToCart() {
        cartLink.clickButton();
        return PlaywrightPageFactory.create(page, CartPage.class);
    }
}
