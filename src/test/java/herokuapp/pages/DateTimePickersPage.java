package herokuapp.pages;

import ru.playwright.factory.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;
import ru.playwright.factory.annotation.FindByXpath;
import ru.playwright.factory.annotation.PageObject;
import ru.playwright.factory.element.Button;
import ru.playwright.factory.element.Div;
import ru.playwright.factory.element.Input;

@PageObject(name = "Date & Time Pickers")
public class DateTimePickersPage extends BasePage<DateTimePickersPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//input[@id='date']")
    @Required
    @ElementTitle("Поле даты")
    public Input dateInput;

    @FindByXpath("//input[@id='time']")
    @Required
    @ElementTitle("Поле времени")
    public Input timeInput;

    @FindByXpath("//button[@id='open-calendar']")
    @Required
    @ElementTitle("Кнопка открытия календаря")
    public Button openCalendar;

    @FindByXpath("//div[@id='calendar']")
    @ElementTitle("Календарь")
    public Div calendar;

    @FindByXpath("//p[@id='native-result']")
    @ElementTitle("Результат выбора даты и времени")
    public Div nativeResult;

    @Override
    protected String path() {
        return "/date_pickers";
    }

    

    @Step("Заполняю поле даты значением '{0}'")
    public DateTimePickersPage setDate(String date) {
        dateInput.fill(date);
        return this;
    }

    @Step("Заполняю поле времени значением '{0}'")
    public DateTimePickersPage setTime(String time) {
        timeInput.fill(time);
        return this;
    }

    @Step("Проверяю, что результат содержит '{0}'")
    public DateTimePickersPage assertResultContains(String expected) {
        nativeResult.assertContainsText(expected);
        return this;
    }

    @Step("Открываю календарь")
    public DateTimePickersPage openCalendar() {
        openCalendar.clickButton();
        return this;
    }

    @Step("Проверяю, что календарь открыт")
    public DateTimePickersPage assertCalendarVisible() {
        calendar.assertIsVisible();
        return this;
    }
}
