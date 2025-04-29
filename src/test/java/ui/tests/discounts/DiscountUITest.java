package ui.tests.discounts;

import io.qameta.allure.Description;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.page.DiscountsPage;
import ru.modulkassa.page.SignInPage;
import ru.modulkassa.util.ApiHelperUtil;
import ru.modulkassa.util.FakerUtil;
import ui.base.UserBaseUITest;

public class DiscountUITest extends UserBaseUITest {

    @Override
    @BeforeEach
    @Description("Создание точки продаж")
    public void setUp() {
        super.setUp();
        ApiHelperUtil.createBlankRetailPoint(user);
    }

    @Test
    @Description("Успешное создание первой скидки")
    public void successDiscountCreateTest(){
        String discountName = FakerUtil.generateDiscountName();
        String discountSize = FakerUtil.generateStringDiscountSize();

        DiscountsPage discountsPage = new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopupIShopUnderControl()
                .clickJoyRideCloseButton()
                .clickDiscountsNavButton()
                .checkHasNoOneDiscount()
                .clickAddDiscountButton()
                .titleOnLayerIsDisplayed()
                .inputDiscountName(discountName)
                .inputDiscountSize(discountSize)
                .clickSaveButton()
                .checkAddDiscountNotificationIsDisplayed();

        Integer firstRaw = 1;
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(discountsPage.getDiscountCodeFromRow(firstRaw)).isNotNull().isNotEmpty();
            softly.assertThat(discountsPage.getDiscountNameFromRow(firstRaw)).isEqualTo(discountName);
            softly.assertThat(discountsPage.getDiscountSizeFromRow(firstRaw)).isEqualTo(discountSize);
        });
    }

    @Test
    @Description("Успешное редактирование скидки")
    public void successDiscountEditTest() {
        String discountName = FakerUtil.generateDiscountName();
        String discountSize = FakerUtil.generateStringDiscountSize();

        DiscountsPage discountsPage = new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopupIShopUnderControl()
                .clickJoyRideCloseButton()
                .clickDiscountsNavButton()
                .clickAddDiscountButton()
                .titleOnLayerIsDisplayed()
                .inputDiscountName(FakerUtil.generateDiscountName())
                .inputDiscountSize(FakerUtil.generateStringDiscountSize())
                .clickSaveButton();

        Integer firstRaw = 1;
        String discountCode = discountsPage.getDiscountCodeFromRow(firstRaw);

        discountsPage
                .clickDiscountRaw(firstRaw)
                .checkEditLayerTitle()
                .clearFormData()
                .inputDiscountName(discountName)
                .inputDiscountSize(discountSize)
                .clickSaveButton()
                .checkEditNotificationIsDisplayed();

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(discountsPage.getDiscountCodeFromRow(firstRaw)).isEqualTo(discountCode);
            softly.assertThat(discountsPage.getDiscountNameFromRow(firstRaw)).isEqualTo(discountName);
            softly.assertThat(discountsPage.getDiscountSizeFromRow(firstRaw)).isEqualTo(discountSize);
        });
    }

    @Test
    @Description("Успешное создание двух разных скидок")
    public void successTwoDiscountCreateTest() throws InterruptedException {
        DiscountsPage discountsPage = new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopupIShopUnderControl()
                .clickJoyRideCloseButton()
                .clickDiscountsNavButton()
                .checkHasNoOneDiscount()
                .clickAddDiscountButton()
                .titleOnLayerIsDisplayed()
                .inputDiscountName(FakerUtil.generateDiscountName())
                .inputDiscountSize(FakerUtil.generateStringDiscountSize())
                .clickSaveButton();

        Thread.sleep(1000);

        discountsPage
                .clickAddDiscountButton()
                .inputDiscountName(FakerUtil.generateDiscountName())
                .inputDiscountSize(FakerUtil.generateStringDiscountSize())
                .clickSaveButton()
                .checkAddDiscountNotificationIsDisplayed();

        Thread.sleep(1000);

        Integer firstRaw = 1;
        Integer secondRaw = 2;
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(discountsPage.getDiscountNameFromRow(firstRaw))
                    .isNotEqualTo(discountsPage.getDiscountNameFromRow(secondRaw));
            softly.assertThat(discountsPage.getDiscountSizeFromRow(secondRaw))
                    .isNotEqualTo(discountsPage.getDiscountSizeFromRow(firstRaw));
            softly.assertThat(discountsPage.getDiscountCodeFromRow(firstRaw))
                    .isNotEqualTo(discountsPage.getDiscountCodeFromRow(secondRaw));
            softly.assertThat(discountsPage.getCountRaw()).isEqualTo(2);
        });
    }

    @Test
    @Description("Успешное удаление одной скидки в окне редактирования")
    public void successDiscountDeleteTest() throws InterruptedException {
        DiscountsPage discountsPage = new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopupIShopUnderControl()
                .clickJoyRideCloseButton()
                .clickDiscountsNavButton()
                .clickAddDiscountButton()
                .titleOnLayerIsDisplayed()
                .inputDiscountName(FakerUtil.generateDiscountName())
                .inputDiscountSize(FakerUtil.generateStringDiscountSize())
                .clickSaveButton();

        Thread.sleep(1000);

        discountsPage
                .clickAddDiscountButton()
                .inputDiscountName(FakerUtil.generateDiscountName())
                .inputDiscountSize(FakerUtil.generateStringDiscountSize())
                .clickSaveButton();

        Thread.sleep(1000);

        Integer firstRaw = 1;
        Integer rawCount = 2;
        Assertions.assertThat(discountsPage.getCountRaw()).isEqualTo(rawCount);
        String firstDiscountCode = discountsPage.getDiscountCodeFromRow(firstRaw);

        discountsPage
                .clickDiscountRaw(2)
                .clickDeleteDiscountButton()
                .checkDeleteWarningText()
                .clickAcceptDeleteButton()
                .checkDeleteNotificationIsDisplayed();

        rawCount = 1;
        Assertions.assertThat(discountsPage.getCountRaw()).isEqualTo(rawCount);
        Assertions.assertThat(discountsPage.getDiscountCodeFromRow(firstRaw))
                .isNotNull().isEqualTo(firstDiscountCode);
    }

    @Test
    @Description("Успешное удаление нескольких скидок через выбор всех чекбоксов")
    public void successAllDiscountDeleteTest() throws InterruptedException {
        DiscountsPage discountsPage = new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopupIShopUnderControl()
                .clickJoyRideCloseButton()
                .clickDiscountsNavButton()
                .clickAddDiscountButton()
                .titleOnLayerIsDisplayed()
                .inputDiscountName(FakerUtil.generateDiscountName())
                .inputDiscountSize(FakerUtil.generateStringDiscountSize())
                .clickSaveButton();

        Thread.sleep(1000);

        discountsPage
                .clickAddDiscountButton()
                .inputDiscountName(FakerUtil.generateDiscountName())
                .inputDiscountSize(FakerUtil.generateStringDiscountSize())
                .clickSaveButton();

        Thread.sleep(1000);

        Assertions.assertThat(discountsPage.getCountRaw()).isEqualTo(2);

        discountsPage
                .clickChooseAllCheckBox()
                .checkSelectedForDeleteCount(2)
                .clickDeleteSelectedButton()
                .clickAcceptDeleteButton()
                .checkDeleteSelectedDiscountNotificationIsDisplayed()
                .checkHasNoOneDiscount();
    }

    @Test
    @Description("Поиск скидки по наименованию")
    public void searchDiscountTest() throws InterruptedException {
        String discountName = FakerUtil.generateDiscountName();
        DiscountsPage discountsPage = new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopupIShopUnderControl()
                .clickJoyRideCloseButton()
                .clickDiscountsNavButton()
                .checkHasNoOneDiscount()
                .clickAddDiscountButton()
                .titleOnLayerIsDisplayed()
                .inputDiscountName(discountName)
                .inputDiscountSize(FakerUtil.generateStringDiscountSize())
                .clickSaveButton();

        Thread.sleep(1000);
        discountsPage
                .clickAddDiscountButton()
                .inputDiscountName(FakerUtil.generateDiscountName())
                .inputDiscountSize(FakerUtil.generateStringDiscountSize())
                .clickSaveButton();

        discountsPage
                .inputSearchField(discountName);

        Thread.sleep(1000);
        Integer firstRaw = 1;
        Integer rawCount = 1;
        Assertions.assertThat(discountsPage.getCountRaw()).isEqualTo(rawCount);
        Assertions.assertThat(discountsPage.getDiscountNameFromRow(firstRaw)).isEqualTo(discountName);
    }
}
