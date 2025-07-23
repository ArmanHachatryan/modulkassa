package ui.tests.contragents;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.apiClient.RetailPointApiClient;
import ru.modulkassa.apiDto.retailPoint.RetailPoint;
import ru.modulkassa.apiFixture.ContragentFixture;
import ru.modulkassa.common.constants.ContragentRole;
import ru.modulkassa.common.constants.ContragentStatus;
import ru.modulkassa.common.constants.RetailPointType;
import ru.modulkassa.page.SignInPage;
import ru.modulkassa.page.contragent.ContragentPage;
import ru.modulkassa.page.contragent.ContragentPageAddLayer;
import ru.modulkassa.page.contragent.dto.UIContragentFormData;
import ru.modulkassa.page.contragent.dto.UIContragentTableRowData;
import ru.modulkassa.util.FakerDataGenerator;
import ui.base.UserBaseUITest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ContragentUITest extends UserBaseUITest {

	protected RetailPoint retailPoint;
	protected ContragentPage contragentPage;

	@Override
	@BeforeEach
	public void setUp() {
		super.setUp();
		retailPoint = RetailPointApiClient.createRetailPoint(user, RetailPointType.BLANK);
		contragentPage = new SignInPage()
				.openPage()
				.logIn(user.getEmail(), user.getPassword())
				.clickCloseButtonOnPopup()
				.clickCloseButtonOnJoyRide()
				.clickContragentsNavButton();
	}

	@Test
	@Description("Проверка переключателя 'показывать только кассиров'")
	public void switchToggleShowOnlyCashiersTest() {
		int expectedContragentCount = 1;
		contragentPage
				.goToTable()
				.switchToggle()
				.getContragentCounter(expectedContragentCount);

		List<UIContragentTableRowData> contragents = contragentPage.goToTable().parseTable();
		contragents.forEach(
				x -> assertThat(x.getRole()).contains(ContragentRole.CASHIER.getRuName())
		);
	}

	@Test
	@Description("Удалить стандартных контрагентов после создания точки продаж с типом BLANK с помощью выделения чекбоксов")
	public void deleteAllContragentsTest() {
		int expectedSelectedForDeleteCount = 6;
		contragentPage
				.goToTable()
				.clickMassiveCheckBox()
				.checkSelectedForDeleteCount(expectedSelectedForDeleteCount)
				.clickDeleteSelectedButton()
				.clickAcceptDeleteButton()
				.deleteSelectedContragentNotifyIsDisplayed()
				.titleIsDisplayed()
				.noOneContragent();
	}

	@Test
	@Description("Создание контрагента с выбором всех ролей и заполнением всех доступных полей")
	public void createContragentsTest() {
		Allure.step("Удаляем контрагентов созданных по дефолту", () -> {
			contragentPage
					.goToTable()
					.clickMassiveCheckBox()
					.clickDeleteSelectedButton()
					.clickAcceptDeleteButton();
		});

		UIContragentFormData expectedContragentFormData = ContragentFixture.generateFormData();
		UIContragentTableRowData expectedContragentTableRowData = UIContragentTableRowData.builder()
				.name(expectedContragentFormData.getName())
				.role(expectedContragentFormData.getRole())
				.status(expectedContragentFormData.getStatus())
				.build();

		contragentPage
				.clickAddContragentButton()
				.clickCloseButtonOnJoyRide()
				.fillForm(expectedContragentFormData)
				.chooseContragentRole(ContragentRole.EMPLOYEE) //нужен для обхода дефекта MK-14979 (после решения бага просто удалить)
				.checkAddLayerText()
				.clickSaveButton()
				.addContragentNotifyIsDisplayed();

		String actualCounterText = contragentPage.goToTable().getContragentCounter(1);
		List<UIContragentTableRowData> contragentTableData = contragentPage.goToTable().parseTable();
		UIContragentTableRowData contragentTableRowData = contragentTableData.get(0);

		UIContragentFormData contragentFormData = contragentPage
				.goToTable()
				.clickOnContragent(contragentTableRowData.getName())
				.parseForm();

		assertThat(contragentTableData.size()).isEqualTo(1);
		assertThat(contragentTableRowData).isEqualTo(expectedContragentTableRowData);
		assertThat(actualCounterText).isEqualTo("1 КОНТРАГЕНТ");
		assertThat(contragentFormData).isEqualTo(expectedContragentFormData);
	}

	@Test
	@Description("Редактирование контрагента Администратор после создания точки продаж с типом BLANK")
	public void editContragentTest() {
		UIContragentFormData expectedContragentFormData = UIContragentFormData.builder()
				.role(ContragentFixture.generateListRoles(ContragentRole.EMPLOYEE, ContragentRole.ADMINISTRATOR))
				.name(FakerDataGenerator.generateUserFullName())
				.password(FakerDataGenerator.generateContragentPassword())
				.position(FakerDataGenerator.generatePosition())
				.status(ContragentStatus.ACTIVE.getRuName())
				.inn(FakerDataGenerator.generateIndividualInn())
				.build();

		UIContragentFormData contragentFormDataBeforeEdit = contragentPage
				.goToTable()
				.clickOnContragent(ContragentRole.ADMINISTRATOR.getRuName())
				.parseForm();

		contragentPage
				.goToTable()
				.clickOnContragent(ContragentRole.ADMINISTRATOR.getRuName())
				.titleIsDisplayed()
				.inputNameField(expectedContragentFormData.getName())
				.inputPasswordField(expectedContragentFormData.getPassword())
				.inputPositionField(expectedContragentFormData.getPosition())
				.inputINNField(expectedContragentFormData.getInn())
				.clickSaveButton();

		UIContragentFormData contragentFormDataAfterEdit = contragentPage
				.goToTable()
				.waitFor()
				.clickOnContragent(expectedContragentFormData.getName())
				.parseForm();

		assertThat(contragentFormDataAfterEdit).isEqualTo(expectedContragentFormData);
		assertThat(contragentFormDataAfterEdit).isNotEqualTo(contragentFormDataBeforeEdit);
	}

	@Test
	@Description("Найти контрагента с помощью поля для поиска")
	public void searchContragentTest() {
		String name = FakerDataGenerator.generateUserFullName();
		String status = ContragentStatus.INACTIVE.getRuName();

		List<UIContragentTableRowData> contragentTableData = contragentPage
				.clickAddContragentButton()
				.clickCloseButtonOnJoyRide()
				.inputNameField(name)
				.chooseStatus(status)
				.clickSaveButton()
				.goToTable()
				.inputSearchField(name)
				.waitFor()
				.parseTable();

		UIContragentTableRowData contragentTableRowData = contragentTableData.get(0);

		assertThat(contragentTableData.size()).isEqualTo(1);
		assertThat(contragentTableRowData.getName()).isEqualTo(name);
		assertThat(contragentTableRowData.getStatus()).isEqualTo(status);
	}

	@Test
	@Description("Поля пароль и должность отображаются при выборе роли Кассир")
	public void fieldPasswordAndPositionIsExistWhenRoleCashierTest() {
		fieldPasswordAndPositionIsExistTest(ContragentRole.CASHIER);
	}

	@Test
	@Description("Поля пароль и должность отображаются при выборе роли Администратор")
	public void fieldPasswordAndPositionIsExistWhenRoleAdminTest() {
		fieldPasswordAndPositionIsExistTest(ContragentRole.ADMINISTRATOR);
	}

	public void fieldPasswordAndPositionIsExistTest(ContragentRole contragentRole) {
		ContragentPageAddLayer contragentPageAddLayer = contragentPage
				.clickAddContragentButton()
				.clickCloseButtonOnJoyRide();

		assertThat(contragentPageAddLayer.getPasswordField().exists()).isEqualTo(false);
		assertThat(contragentPageAddLayer.getPositionField().exists()).isEqualTo(false);

		contragentPageAddLayer
				.chooseContragentRole(contragentRole)
				.checkAddLayerText();

		assertThat(contragentPageAddLayer.getPasswordField().exists()).isEqualTo(true);
		assertThat(contragentPageAddLayer.getPositionField().getValue()).isEqualTo(ContragentRole.CASHIER.getRuName());
	}

	@Test
	@Description("Поля КПП, Адресс и Телефон отображаются при выборе роли Поставщик")
	public void fieldKppAddressPhoneIsExistWhenRoleProviderTest() {
		ContragentPageAddLayer contragentPageAddLayer = contragentPage
				.clickAddContragentButton()
				.clickCloseButtonOnJoyRide();

		assertThat(contragentPageAddLayer.getKppField().exists()).isEqualTo(false);
		assertThat(contragentPageAddLayer.getAddressField().exists()).isEqualTo(false);
		assertThat(contragentPageAddLayer.getPhoneField().exists()).isEqualTo(false);

		contragentPageAddLayer
				.chooseContragentRole(ContragentRole.PROVIDER);

		assertThat(contragentPageAddLayer.getKppField().exists()).isEqualTo(true);
		assertThat(contragentPageAddLayer.getAddressField().exists()).isEqualTo(true);
		assertThat(contragentPageAddLayer.getPhoneField().exists()).isEqualTo(true);
	}
}
