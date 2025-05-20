package ui.tests.discounts;

import io.qameta.allure.Description;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.page.DiscountsPage;
import ru.modulkassa.page.SignInPage;
import ru.modulkassa.util.ApiHandlerUtil;
import ru.modulkassa.util.RandomDataGeneratorUtil;
import ui.base.UserBaseUITest;

public class DiscountUITest extends UserBaseUITest {

    @Override
    @BeforeEach
    @Description("Создание точки продаж")
    public void setUp() {
        super.setUp();
        ApiHandlerUtil.createBlankRetailPoint(user);
    }

    @Test
    @Description("Успешное создание первой скидки")
    public void successDiscountCreateTest(){
        String discountName = RandomDataGeneratorUtil.generateDiscountName();
        String discountSize = RandomDataGeneratorUtil.generateDiscountSize();

        DiscountsPage discountsPage = new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopup()
                .clickJoyRideCloseButton()
                .clickDiscountsNavButton()
                .checkHasNoOneDiscount()
                .clickAddDiscountButton()
                .titleOnLayerIsDisplayed()
                .inputDiscountName(discountName)
                .inputDiscountSize(discountSize)
                .clickSaveButton()
                .checkAddDiscountNotificationIsDisplayed()
                .checkCounter(1);

        int firstRaw = 1;
        Assertions.assertThat(discountsPage.getDiscountCodeFromRow(firstRaw)).isNotNull().isNotEmpty();
        Assertions.assertThat(discountsPage.getDiscountNameFromRow(firstRaw)).isEqualTo(discountName);
        Assertions.assertThat(discountsPage.getDiscountSizeFromRow(firstRaw)).isEqualTo(discountSize);

    }

    @Test
    @Description("Успешное редактирование скидки")
    public void successDiscountEditTest() {
        String discountName = RandomDataGeneratorUtil.generateDiscountName();
        String discountSize = RandomDataGeneratorUtil.generateDiscountSize();

        DiscountsPage discountsPage = new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopup()
                .clickJoyRideCloseButton()
                .clickDiscountsNavButton()
                .clickAddDiscountButton()
                .titleOnLayerIsDisplayed()
                .inputDiscountName(RandomDataGeneratorUtil.generateDiscountName())
                .inputDiscountSize(RandomDataGeneratorUtil.generateDiscountSize())
                .clickSaveButton();

        int firstRaw = 1;
        String discountCode = discountsPage.getDiscountCodeFromRow(firstRaw);

        discountsPage
                .clickDiscountRaw(firstRaw)
                .checkEditLayerTitle()
                .inputDiscountName(discountName)
                .inputDiscountSize(discountSize)
                .clickSaveButton()
                .checkEditNotificationIsDisplayed();

        Assertions.assertThat(discountsPage.getDiscountCodeFromRow(firstRaw)).isEqualTo(discountCode);
        Assertions.assertThat(discountsPage.getDiscountNameFromRow(firstRaw)).isEqualTo(discountName);
        Assertions.assertThat(discountsPage.getDiscountSizeFromRow(firstRaw)).isEqualTo(discountSize);
    }

    @Test
    @Description("Успешное создание двух разных скидок")
    public void successTwoDiscountCreateTest() throws InterruptedException {
        int discountCount = 2;
        DiscountsPage discountsPage = new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopup()
                .clickJoyRideCloseButton()
                .clickDiscountsNavButton();

        for (int i = 0; i < discountCount; i++) {
            discountsPage
                    .clickAddDiscountButton()
                    .titleOnLayerIsDisplayed()
                    .inputDiscountName(RandomDataGeneratorUtil.generateDiscountName())
                    .inputDiscountSize(RandomDataGeneratorUtil.generateDiscountSize())
                    .clickSaveButton();

            Thread.sleep(1000);
        }

        discountsPage
                .checkCounter(discountCount);

        int firstRaw = 1;
        int secondRaw = 2;
        Assertions.assertThat(discountsPage.getDiscountNameFromRow(firstRaw))
                    .isNotEqualTo(discountsPage.getDiscountNameFromRow(secondRaw));
        Assertions.assertThat(discountsPage.getDiscountSizeFromRow(secondRaw))
                    .isNotEqualTo(discountsPage.getDiscountSizeFromRow(firstRaw));
        Assertions.assertThat(discountsPage.getDiscountCodeFromRow(firstRaw))
                    .isNotEqualTo(discountsPage.getDiscountCodeFromRow(secondRaw));

    }

    @Test
    @Description("Успешное удаление одной скидки в окне редактирования")
    public void successDiscountDeleteTest() throws InterruptedException {
        DiscountsPage discountsPage = new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopup()
                .clickJoyRideCloseButton()
                .clickDiscountsNavButton();

        for (int i = 0; i < 2; i++) {
            discountsPage
                    .clickAddDiscountButton()
                    .titleOnLayerIsDisplayed()
                    .inputDiscountName(RandomDataGeneratorUtil.generateDiscountName())
                    .inputDiscountSize(RandomDataGeneratorUtil.generateDiscountSize())
                    .clickSaveButton();

            Thread.sleep(1000);
        }

        int raw = 1;
        String expectedDiscountCode = discountsPage.getDiscountCodeFromRow(raw);
        discountsPage
                .clickDiscountRaw(2)
                .clickDeleteDiscountButton()
                .checkDeleteWarningText()
                .clickAcceptDeleteButton()
                .checkDeleteNotificationIsDisplayed()
                .checkCounter(1);

        Assertions.assertThat(discountsPage.getDiscountCodeFromRow(raw)).isNotNull().isEqualTo(expectedDiscountCode);
    }

    @Test
    @Description("Успешное удаление нескольких скидок через выбор всех чекбоксов")
    public void successAllDiscountDeleteTest() throws InterruptedException {
        int discountCount = 5;

        DiscountsPage discountsPage = new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopup()
                .clickJoyRideCloseButton()
                .clickDiscountsNavButton();

        for (int i = 0; i < discountCount; i++) {
            discountsPage
                    .clickAddDiscountButton()
                    .titleOnLayerIsDisplayed()
                    .inputDiscountName(RandomDataGeneratorUtil.generateDiscountName())
                    .inputDiscountSize(RandomDataGeneratorUtil.generateDiscountSize())
                    .clickSaveButton();

            Thread.sleep(1000);
        }

        discountsPage
                .clickChooseAllCheckBox()
                .checkSelectedForDeleteCount(discountCount)
                .clickDeleteSelectedButton()
                .clickAcceptDeleteButton()
                .checkDeleteSelectedDiscountNotificationIsDisplayed()
                .checkHasNoOneDiscount();
    }

    @Test
    @Description("Поиск скидки по наименованию")
    public void searchDiscountTest() throws InterruptedException {
        String discountName = RandomDataGeneratorUtil.generateDiscountName();
        DiscountsPage discountsPage = new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopup()
                .clickJoyRideCloseButton()
                .clickDiscountsNavButton()
                .clickAddDiscountButton()
                .titleOnLayerIsDisplayed()
                .inputDiscountName(discountName)
                .inputDiscountSize(RandomDataGeneratorUtil.generateDiscountSize())
                .clickSaveButton();

        Thread.sleep(1000);

        for (int i = 0; i < 2; i++) {
            discountsPage
                    .clickAddDiscountButton()
                    .titleOnLayerIsDisplayed()
                    .inputDiscountName(RandomDataGeneratorUtil.generateDiscountName())
                    .inputDiscountSize(RandomDataGeneratorUtil.generateDiscountSize())
                    .clickSaveButton();

            Thread.sleep(1000);
        }

        discountsPage
                .inputSearchField(discountName)
                .checkCounter(1);

        Assertions.assertThat(discountsPage.getDiscountNameFromRow(1)).isEqualTo(discountName);
    }
}
