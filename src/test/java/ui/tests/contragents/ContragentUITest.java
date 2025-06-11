package ui.tests.contragents;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.apiClient.RetailPointApiClient;
import ru.modulkassa.common.constants.ContragentRole;
import ru.modulkassa.common.constants.ContragentStatus;
import ru.modulkassa.common.constants.RetailPointType;
import ru.modulkassa.dto.retailPoint.RetailPoint;
import ru.modulkassa.dtoFront.contragent.ContragentFormData;
import ru.modulkassa.dtoFront.contragent.ContragentTableRowData;
import ru.modulkassa.fixture.ContragentFixture;
import ru.modulkassa.page.SignInPage;
import ru.modulkassa.page.contragent.ContragentPage;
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

		List<ContragentTableRowData> contragents = contragentPage.goToTable().parseTable();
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

		ContragentFormData expectedContragentFormData = ContragentFixture.generateFormData();
		ContragentTableRowData expectedContragentTableRowData = ContragentTableRowData.builder()
				.name(expectedContragentFormData.getName())
				.role(expectedContragentFormData.getRole())
				.status(expectedContragentFormData.getStatus())
				.build();

		contragentPage
				.clickAddContragentButton()
				.clickCloseButtonOnJoyRide()
				.fillForm(expectedContragentFormData)
				.chooseContragentRole(ContragentRole.EMPLOYEE) // нужен так как есть баг что 3-я роль не нажимается сразу
				.checkAddLayerText()
				.clickSaveButton()
				.addContragentNotifyIsDisplayed();

		String actualCounterText = contragentPage.goToTable().getContragentCounter(1);
		List<ContragentTableRowData> contragentTableData = contragentPage.goToTable().parseTable();
		ContragentTableRowData contragentTableRowData = contragentTableData.get(0);

		ContragentFormData contragentFormData = contragentPage
				.goToTable()
				.clickOnContragent(contragentTableRowData.getName())
				.parseForm();

		assertThat(contragentTableData.size()).isEqualTo(1);
		assertThat(contragentTableRowData).isEqualTo(expectedContragentTableRowData);
		assertThat(actualCounterText).isEqualTo("1 КОНТРАГЕНТ");
		assertThat(contragentFormData).isEqualTo(expectedContragentFormData);
	}

	@Test
	@Description("Найти контрагента с помощью поля для поиска")
	public void searchContragentTest() {
		String name = FakerDataGenerator.generateUserFullName();
		String status = ContragentStatus.INACTIVE.getRuName();

		List<ContragentTableRowData> contragentTableData = contragentPage
				.clickAddContragentButton()
				.clickCloseButtonOnJoyRide()
				.inputNameField(name)
				.chooseStatus(status)
				.clickSaveButton()
				.goToTable()
				.inputSearchField(name)
				.waitFor()
				.parseTable();

		ContragentTableRowData contragentTableRowData = contragentTableData.get(0);

		assertThat(contragentTableData.size()).isEqualTo(1);
		assertThat(contragentTableRowData.getName()).isEqualTo(name);
		assertThat(contragentTableRowData.getStatus()).isEqualTo(status);
	}
}
