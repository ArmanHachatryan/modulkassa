package ui.tests.contragents;

import io.qameta.allure.Description;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.common.constants.ContragentRole;
import ru.modulkassa.dto.request.RetailPoint;
import ru.modulkassa.dto.response.ContragentData;
import ru.modulkassa.page.ContragentPage;
import ru.modulkassa.page.SignInPage;
import ru.modulkassa.util.ApiHandlerUtil;
import ru.modulkassa.util.RandomDataGeneratorUtil;
import ru.modulkassa.util.HelperUtil;
import ui.base.UserBaseUITest;

import java.util.ArrayList;
import java.util.Collections;

public class ContragentUITest extends UserBaseUITest {

    protected RetailPoint retailPoint;

    @Override
    @BeforeEach
    @Description("Создание точки продаж")
    public void setUp() {
        super.setUp();
        retailPoint = ApiHandlerUtil.createBlankRetailPoint(user);
    }

    @Test
    @Description("После создания точки продаж по дефолту уже создано 6 контрагентов")
    public void contragentsCreatedByDefaultAfterCreatingRetailPointTest() {
        int expectedContragentCount = 6;
        new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopup()
                .clickJoyRideCloseButton()
                .clickContragentsNavButton()
                .checkTitle()
                .checkCounter(expectedContragentCount);
    }

    @Test
    @Description("Проверка переключателя 'показывать только кассиров'")
    public void switchToggleShowOnlyCashiersTest() {
        int expectedContragentCount = 1;
        int row = 1;
        String role = ContragentRole.CASHIER.getRuName();

        ContragentPage contragentPage = new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopup()
                .clickJoyRideCloseButton()
                .clickContragentsNavButton()
                .switchToggle()
                .checkCounter(expectedContragentCount);

        Assertions.assertThat(contragentPage.getContragentRoleFromRaw(row)).isEqualTo(role);
    }

    @Test
    @Description("Удалить всех контрагентов с помощью выделения чекбоксов")
    public void deleteAllContragentsTest() {
        int expectedSelectedForDeleteCount = 6;
        new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopup()
                .clickJoyRideCloseButton()
                .clickContragentsNavButton()
                .clickChooseAllCheckBox()
                .checkSelectedForDeleteCount(expectedSelectedForDeleteCount)
                .clickDeleteSelectedButton()
                .clickAcceptDeleteButton()
                .checkNotificationAfterDeleteSelectedContragent()
                .checkHasNoOneContragent();
    }

    @Test
    @Description("Создание контрагента с выбором всех ролей и заполнением всех доступных полей")
    public void createContragentsTest() {
        String cashierName = RandomDataGeneratorUtil.generateUserFullName();
        String password = RandomDataGeneratorUtil.generateContragentPassword();
        String position = RandomDataGeneratorUtil.generatePosition();
        String inn = RandomDataGeneratorUtil.generateIndividualInn();
        String kpp = RandomDataGeneratorUtil.generateKPP();
        String address = RandomDataGeneratorUtil.generateAddress();
        String phone = RandomDataGeneratorUtil.generateNumber("8");

        ArrayList<String> listRoles = new ArrayList<>();
        Collections.addAll(listRoles, ContragentRole.CASHIER.name(), ContragentRole.CUSTOMER.name(),
                ContragentRole.EMPLOYEE.name(), ContragentRole.ADMINISTRATOR.name(),
                ContragentRole.SERVICE_PROVIDER.name(), ContragentRole.PROVIDER.name());

        new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopup()
                .clickJoyRideCloseButton()
                .clickContragentsNavButton()
                .clickChooseAllCheckBox()
                .clickDeleteSelectedButton()
                .clickAcceptDeleteButton()
                .clickAddContragentButton()
                .closeJoyride()
                .chooseContragentRole(
                        ContragentRole.ADMINISTRATOR, ContragentRole.EMPLOYEE,
                        ContragentRole.PROVIDER, ContragentRole.CASHIER,
                        ContragentRole.CUSTOMER, ContragentRole.SERVICE_PROVIDER)
                .checkAddLayerText()
                .inputNameField(cashierName)
                .inputPasswordField(password)
                .inputPositionField(position)
                .inputINNField(inn)
                .inputKPPField(kpp)
                .inputAddressField(address)
                .inputPhoneField(phone)
                .clickSaveButton()
                .checkNotificationAfterAddContragent()
                .checkCounter(1);

        ContragentData actualData = ApiHandlerUtil.getFirstContragent(user, retailPoint);

        Assertions.assertThat(HelperUtil.isGuid(actualData.getCode())).isTrue();
        Assertions.assertThat(actualData.getName()).isEqualTo(cashierName);
        Assertions.assertThat(actualData.getPassword()).isEqualTo(password);
        Assertions.assertThat(actualData.getPosition()).isEqualTo(position);
        Assertions.assertThat(actualData.getInn()).isEqualTo(inn);
        Assertions.assertThat(actualData.getKpp()).isEqualTo(kpp);
        Assertions.assertThat(actualData.getAddress()).isEqualTo(address);
        Assertions.assertThat(actualData.getPhone()).isEqualTo(phone);
        Assertions.assertThat(actualData.getRoles()).isEqualTo(listRoles);
    }
}
