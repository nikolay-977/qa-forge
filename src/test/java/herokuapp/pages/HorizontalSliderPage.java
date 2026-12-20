package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.element.Input;

@PageObject(name = "Horizontal Slider")
public class HorizontalSliderPage extends BasePage<HorizontalSliderPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//div[@class='sliderContainer']/input[@type='range']")
    @Required
    @ElementTitle("Горизонтальный слайдер")
    public Input range;

    @FindByXpath("//span[@id='range']")
    @ElementTitle("Значение слайдера")
    public Div value;

    @Override
    protected String path() {
        return "/horizontal_slider";
    }

    

    @Step("Устанавливаю значение слайдера '{0}'")
    public HorizontalSliderPage setValue(String sliderValue) {
        range.getLocator().evaluate(
                "(el, v) => { el.value = v; el.dispatchEvent(new Event('change', {bubbles: true})); }",
                sliderValue);
        return this;
    }

    @Step("Проверяю, что отображается значение слайдера '{0}'")
    public HorizontalSliderPage assertValue(String expected) {
        value.assertContainsText(expected);
        return this;
    }
}
