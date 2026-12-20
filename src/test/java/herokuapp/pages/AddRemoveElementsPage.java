package herokuapp.pages;

import ru.qaforge.annotation.Required;

import io.qameta.allure.Step;
import ru.qaforge.annotation.ElementTitle;
import ru.qaforge.annotation.FindByXpath;
import ru.qaforge.annotation.PageObject;
import ru.qaforge.element.Button;
import ru.qaforge.element.Div;

@PageObject(name = "Add/Remove Elements")
public class AddRemoveElementsPage extends BasePage<AddRemoveElementsPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//div[@class='example']/button")
    @Required
    @ElementTitle("Кнопка Add Element")
    public Button addButton;

    @FindByXpath("//div[@id='elements']/button")
    @ElementTitle("Добавленная кнопка")
    public Div addedButtons;

    @Override
    protected String path() {
        return "/add_remove_elements/";
    }

    

    @Step("Добавляю элемент")
    public AddRemoveElementsPage addElement() {
        addButton.clickButton();
        return this;
    }

    @Step("Добавляю элементов: {0}")
    public AddRemoveElementsPage addElements(int count) {
        for (int i = 0; i < count; i++) {
            addButton.clickButton();
        }
        return this;
    }

    @Step("Проверяю количество добавленных элементов: {0}")
    public AddRemoveElementsPage assertAddedCount(int expected) {
        addedButtons.assertHasCount(expected);
        return this;
    }

    @Step("Удаляю первый добавленный элемент")
    public AddRemoveElementsPage deleteFirstAdded() {
        addedButtons.first().click();
        return this;
    }
}
