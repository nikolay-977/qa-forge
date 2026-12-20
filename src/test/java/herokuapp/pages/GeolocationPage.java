package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Button;
import ru.playwright.factory.element.Div;

@PageObject(name = "Geolocation")
public class GeolocationPage extends BasePage<GeolocationPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//div[@class='example']/button")
    @Required
    @ElementTitle("Кнопка Where am I?")
    public Button whereAmIButton;

    @FindByXpath("//p[@id='demo']")
    @Required
    @ElementTitle("Результат геолокации")
    public Div demo;

    @Override
    protected String path() {
        return "/geolocation";
    }

    

    @Step("Нажимаю кнопку Where am I?")
    public GeolocationPage clickWhereAmI() {
        whereAmIButton.clickButton();
        return this;
    }

    @Step("Проверяю, что отображается широта {0} и долгота {1}")
    public GeolocationPage assertCoordinates(String latitude, String longitude) {
        demo.assertContainsText("Latitude: " + latitude);
        demo.assertContainsText("Longitude: " + longitude);
        return this;
    }
}
