package herokuapp.pages;

import ru.qaforge.annotation.Required;

import io.qameta.allure.Step;
import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByXpath;
import ru.qaforge.annotation.PageObject;
import ru.qaforge.element.Div;
import ru.qaforge.element.Input;

@PageObject(name = "Inputs")
public class InputsPage extends BasePage<InputsPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//div[@class='example']/input[@type='number']")
    @Required
    @ElementTitle("Поле ввода числа")
    public Input numberInput;

    @Override
    protected String path() {
        return "/inputs";
    }

    

    @Step("Ввожу число '{0}'")
    public InputsPage typeNumber(String value) {
        numberInput.fill(value);
        return this;
    }

    @Step("Проверяю, что в поле введено значение '{0}'")
    public InputsPage assertValue(String expected) {
        numberInput.assertHasValue(expected);
        return this;
    }
}
