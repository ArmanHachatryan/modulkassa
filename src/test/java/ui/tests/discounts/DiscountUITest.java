package ui.tests.discounts;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.apiClient.RetailPointApiClient;
import ru.modulkassa.common.constants.RetailPointType;
import ru.modulkassa.dtoFront.discount.DiscountTableRowData;
import ru.modulkassa.page.SignInPage;
import ru.modulkassa.page.discount.DiscountPage;
import ru.modulkassa.util.FakerDataGenerator;
import ru.modulkassa.util.Helper;
import ui.base.UserBaseUITest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class DiscountUITest extends UserBaseUITest {

	protected DiscountPage discountPage;

	@Override
	@BeforeEach
	public void setUp() {
		super.setUp();
		RetailPointApiClient.createRetailPoint(user, RetailPointType.EMPTY);
		discountPage = new SignInPage()
				.openPage()
				.logIn(user.getEmail(), user.getPassword())
				.clickCloseButtonOnPopup()
				.clickCloseButtonOnJoyRide()
				.clickDiscountsNavButton();
	}

	@Test
	@Description("Успешное создание первой скидки")
	public void successDiscountCreateTest() {
		String discountName = FakerDataGenerator.generateDiscountName();
		String discountSize = FakerDataGenerator.generateDiscountSize();

		discountPage
				.noOneDiscountIsDisplayed()
				.clickAddDiscountButton()
				.titleIsDisplayed()
				.inputDiscountName(discountName)
				.inputDiscountSize(discountSize)
				.clickSaveButton()
				.addNotifyIsDisplayed();

		List<DiscountTableRowData> discounts = discountPage.goToTable().parseTable();
		DiscountTableRowData discount = discounts.get(0);

		assertThat(discount.getCode()).isNotNull();
		assertThat(discount.getName()).isEqualTo(discountName);
		assertThat(discount.getSize()).isEqualTo(Helper.formatSmart(discountSize));
		assertThat(discountPage.goToTable().getDiscountCounter(1))
				.isEqualTo(discounts.size() + " СКИДКА");
	}

	@Test
	@Description("Успешное создание двух разных скидок")
	public void successTwoDiscountCreateTest() {
		for (int i = 0; i < 2; i++) {
			discountPage
					.clickAddDiscountButton()
					.inputDiscountName(FakerDataGenerator.generateDiscountName())
					.inputDiscountSize(FakerDataGenerator.generateDiscountSize())
					.clickSaveButton()
					.waitFor();
		}

		List<DiscountTableRowData> discounts = discountPage.goToTable().parseTable();
		DiscountTableRowData firstDiscount = discounts.get(0);
		DiscountTableRowData secondDiscount = discounts.get(1);

		assertThat(firstDiscount.getCode()).isNotEqualTo(secondDiscount.getCode());
		assertThat(discountPage.goToTable().getDiscountCounter(2))
				.isEqualTo(discounts.size() + " СКИДКИ");
	}

	@Test
	@Description("Успешное редактирование скидки")
	public void successDiscountEditTest() {
		String discountName = FakerDataGenerator.generateDiscountName();
		String discountSize = FakerDataGenerator.generateDiscountSize();

		discountPage
				.clickAddDiscountButton()
				.inputDiscountName(FakerDataGenerator.generateDiscountName())
				.inputDiscountSize(FakerDataGenerator.generateDiscountSize())
				.clickSaveButton()
				.addNotifyIsDisplayed();

		List<DiscountTableRowData> discountsBefore = discountPage.goToTable().parseTable();
		DiscountTableRowData discountBefore = discountsBefore.get(0);

		discountPage
				.goToTable()
				.clickOnDiscount(discountBefore.getName())
				.titleIsDisplayed()
				.inputDiscountName(discountName)
				.inputDiscountSize(discountSize)
				.clickSaveButton()
				.editNotifyIsDisplayed();

		List<DiscountTableRowData> discountsNow = discountPage.goToTable().parseTable();
		DiscountTableRowData discountNow = discountsNow.get(0);

		assertThat(discountNow.getCode()).isEqualTo(discountBefore.getCode());
		assertThat(discountNow.getName()).isEqualTo(discountName);
		assertThat(discountNow.getSize()).isEqualTo(discountSize);
		assertThat(discountPage.goToTable().getDiscountCounter(1))
				.isEqualTo(discountsNow.size() + " СКИДКА");
	}

	@Test
	@Description("Удаление конкретной скидки в окне редактирования")
	public void successDiscountDeleteTest() {
		Allure.step("Создание скидок", () -> {
			for (int i = 0; i < 2; i++) {
				discountPage
						.clickAddDiscountButton()
						.inputDiscountName(FakerDataGenerator.generateDiscountName())
						.inputDiscountSize(FakerDataGenerator.generateDiscountSize())
						.clickSaveButton()
						.waitFor();
			}
		});

		List<DiscountTableRowData> discountsBefore = discountPage.goToTable().parseTable();
		DiscountTableRowData firstDiscountBefore = discountsBefore.get(0);
		discountPage
				.goToTable()
				.clickOnDiscount(firstDiscountBefore.getName())
				.clickDeleteDiscountButton()
				.deleteWarningIsDisplayed()
				.clickAcceptDeleteButton()
				.deleteNotifyIsDisplayed();

		List<DiscountTableRowData> discountsNow = discountPage.goToTable().parseTable();
		DiscountTableRowData firstDiscountNow = discountsNow.get(0);

		assertThat(discountPage.goToTable().getDiscountCounter(1))
				.isEqualTo(discountsNow.size() + " СКИДКА");

		assertThat(firstDiscountBefore.getCode())
				.isNotNull()
				.isNotEqualTo(firstDiscountNow.getCode());
	}

	@Test
	@Description("Удаление всех скидок через чекбокс выделения всех чек-боксов")
	public void successAllDiscountDeleteTest() {
		int discountCount = 3;
		Allure.step("Создание скидок для последующего удаления", () -> {
			for (int i = 0; i < discountCount; i++) {
				discountPage
						.clickAddDiscountButton()
						.inputDiscountName(FakerDataGenerator.generateDiscountName())
						.inputDiscountSize(FakerDataGenerator.generateDiscountSize())
						.clickSaveButton()
						.waitFor();
			}
		});

		discountPage.goToTable()
				.clickMassiveCheckBox()
				.checkSelectedForDeleteCount(discountCount)
				.clickDeleteSelectedButton()
				.clickAcceptDeleteButton()
				.deleteSelectedNotifyIsDisplayed()
				.noOneDiscountIsDisplayed();
	}

	@Test
	@Description("Поиск скидки по наименованию")
	public void searchDiscountTest() {
		Allure.step("Создание скидок", () -> {
			for (int i = 0; i < 2; i++) {
				discountPage
						.clickAddDiscountButton()
						.inputDiscountName(FakerDataGenerator.generateDiscountName())
						.inputDiscountSize(FakerDataGenerator.generateDiscountSize())
						.clickSaveButton().waitFor();
			}
		});

		List<DiscountTableRowData> discounts = discountPage.goToTable().parseTable();
		DiscountTableRowData firstDiscountBeforeSearch = discounts.get(0);

		discountPage
				.goToTable()
				.inputSearchField(firstDiscountBeforeSearch.getName());

		discountPage.waitFor();

		List<DiscountTableRowData> discountsAfterSearch = discountPage.goToTable().parseTable();
		DiscountTableRowData searchedDiscount = discountsAfterSearch.get(0);

		assertThat(discountsAfterSearch.size()).isEqualTo(1);
		assertThat(searchedDiscount.getName()).isEqualTo(firstDiscountBeforeSearch.getName());
	}
}
