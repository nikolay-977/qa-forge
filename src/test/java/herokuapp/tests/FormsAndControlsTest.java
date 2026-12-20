package herokuapp.tests;

import herokuapp.base.BaseTest;
import herokuapp.pages.CheckboxesPage;
import herokuapp.pages.CustomDropdownPage;
import herokuapp.pages.DateTimePickersPage;
import herokuapp.pages.DropdownPage;
import herokuapp.pages.FormAuthenticationPage;
import herokuapp.pages.FormValidationPage;
import herokuapp.pages.ForgotPasswordPage;
import herokuapp.pages.HorizontalSliderPage;
import herokuapp.pages.InputsPage;
import herokuapp.pages.KeyPressesPage;
import herokuapp.pages.MultipleDropdownPage;
import herokuapp.pages.RadioButtonsPage;
import herokuapp.pages.ReadonlyInputsPage;
import herokuapp.pages.TwoFactorLoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.playwright.factory.core.PlaywrightPageFactory;

class FormsAndControlsTest extends BaseTest {

    @Test
    @DisplayName("Form Authentication — успешный вход")
    void formAuthenticationSuccess() {
        FormAuthenticationPage pageObject =
                PlaywrightPageFactory.create(page, FormAuthenticationPage.class);
        pageObject.open()
                .assertOpened()
                .login(config.herokuappLoginUsername(), config.herokuappLoginPassword())
                .assertLoginSuccess();
    }

    @Test
    @DisplayName("Form Authentication — ошибка при неверных учётных данных")
    void formAuthenticationError() {
        FormAuthenticationPage pageObject =
                PlaywrightPageFactory.create(page, FormAuthenticationPage.class);
        pageObject.open()
                .login("bad_user", "bad_password")
                .assertLoginError("Your username is invalid!");
    }

    @Test
    @DisplayName("Forgot Password — письмо отправлено")
    void forgotPassword() {
        ForgotPasswordPage pageObject = PlaywrightPageFactory.create(page, ForgotPasswordPage.class);
        pageObject.open()
                .assertOpened()
                .retrievePassword("test@example.com")
                .assertEmailSent();
    }

    @Test
    @DisplayName("Form Validation — занятый username показывает ошибку сервера")
    void formValidationTakenUsername() {
        FormValidationPage pageObject = PlaywrightPageFactory.create(page, FormValidationPage.class);
        pageObject.open()
                .assertOpened()
                .fillForm(config.herokuappLoginUsername(), "test@example.com", "25", "password1")
                .submit()
                .assertResultContains("Please fix the errors below")
                .assertUsernameError("Username is already taken");
    }

    @Test
    @DisplayName("Form Validation — успешное создание аккаунта")
    void formValidationSuccess() {
        FormValidationPage pageObject = PlaywrightPageFactory.create(page, FormValidationPage.class);
        String user = "u" + System.currentTimeMillis();
        pageObject.open()
                .fillForm(user, "new@example.com", "25", "password1")
                .submit()
                .assertResultContains("Account created for " + user);
    }

    @Test
    @DisplayName("Two-Factor Login — после логина запрашивается одноразовый код")
    void twoFactorLogin() {
        TwoFactorLoginPage pageObject = PlaywrightPageFactory.create(page, TwoFactorLoginPage.class);
        pageObject.open()
                .assertOpened()
                .login(config.herokuappLoginUsername(), config.herokuappLoginPassword())
                .assertCodeRequested();
    }

    @Test
    @DisplayName("Checkboxes — первый чекбокс отмечается, второй снимается")
    void checkboxes() {
        CheckboxesPage pageObject = PlaywrightPageFactory.create(page, CheckboxesPage.class);
        pageObject.open().assertOpened();
        pageObject.checkbox1.assertIsNotChecked();
        pageObject.checkFirst().checkbox1.assertIsChecked();
        pageObject.uncheckSecond().checkbox2.assertIsNotChecked();
    }

    @Test
    @DisplayName("Radio Buttons — выбор цвета и спорта обновляет результат")
    void radioButtons() {
        RadioButtonsPage pageObject = PlaywrightPageFactory.create(page, RadioButtonsPage.class);
        pageObject.open()
                .assertOpened()
                .selectGreen()
                .assertResultContains("Color: green, Sport: none")
                .selectFootball()
                .assertResultContains("Color: green, Sport: football");
    }

    @Test
    @DisplayName("Dropdown List — выбор Option 1")
    void dropdown() {
        DropdownPage pageObject = PlaywrightPageFactory.create(page, DropdownPage.class);
        pageObject.open()
                .assertOpened()
                .selectByValue("1")
                .dropdown.assertHasValue("1");
    }

    @Test
    @DisplayName("Multiple Select Dropdown — выбор нескольких опций")
    void multipleDropdown() {
        MultipleDropdownPage pageObject = PlaywrightPageFactory.create(page, MultipleDropdownPage.class);
        pageObject.open()
                .assertOpened()
                .selectOptions("1", "3")
                .assertSelectedValues("1", "3");
    }

    @Test
    @DisplayName("Custom Dropdown — выбор Banana")
    void customDropdown() {
        CustomDropdownPage pageObject = PlaywrightPageFactory.create(page, CustomDropdownPage.class);
        pageObject.open()
                .assertOpened()
                .openDropdown()
                .selectBanana()
                .assertSelected("banana");
    }

    @Test
    @DisplayName("Date & Time Pickers — ввод даты и времени")
    void dateTimePickers() {
        DateTimePickersPage pageObject = PlaywrightPageFactory.create(page, DateTimePickersPage.class);
        pageObject.open()
                .assertOpened()
                .setDate("2026-04-15")
                .setTime("12:30")
                .assertResultContains("date: 2026-04-15")
                .assertResultContains("time: 12:30");
    }

    @Test
    @DisplayName("Date & Time Pickers — открытие календаря")
    void dateTimePickersCalendar() {
        DateTimePickersPage pageObject = PlaywrightPageFactory.create(page, DateTimePickersPage.class);
        pageObject.open()
                .openCalendar()
                .assertCalendarVisible();
    }

    @Test
    @DisplayName("Horizontal Slider — установка значения")
    void horizontalSlider() {
        HorizontalSliderPage pageObject = PlaywrightPageFactory.create(page, HorizontalSliderPage.class);
        pageObject.open()
                .assertOpened()
                .setValue("3")
                .assertValue("3");
    }

    @Test
    @DisplayName("Inputs — ввод числа")
    void inputs() {
        InputsPage pageObject = PlaywrightPageFactory.create(page, InputsPage.class);
        pageObject.open()
                .assertOpened()
                .typeNumber("42")
                .assertValue("42");
    }

    @Test
    @DisplayName("Read-only Inputs — переключение readonly и проверка disabled")
    void readonlyInputs() {
        ReadonlyInputsPage pageObject = PlaywrightPageFactory.create(page, ReadonlyInputsPage.class);
        pageObject.open()
                .assertOpened()
                .typeIntoTextfield("hello")
                .assertTextfieldValue("hello")
                .checkToggle()
                .assertTextfieldReadonly()
                .assertAlwaysReadonly()
                .assertDisabled();
    }

    @Test
    @DisplayName("Key Presses — нажатие клавиши отображается в результате")
    void keyPresses() {
        KeyPressesPage pageObject = PlaywrightPageFactory.create(page, KeyPressesPage.class);
        pageObject.open()
                .assertOpened()
                .pressKey("A")
                .assertResultContains("You entered: A");
    }
}
