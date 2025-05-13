package ui.tests.contragents;

import io.qameta.allure.Description;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.checkerframework.checker.units.qual.A;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.common.constants.ContragentRole;
import ru.modulkassa.common.constants.HttpStatus;
import ru.modulkassa.dto.request.RetailPoint;
import ru.modulkassa.dto.response.ContragentData;
import ru.modulkassa.dto.response.Contragents;
import ru.modulkassa.page.ContragentPage;
import ru.modulkassa.page.SignInPage;
import ru.modulkassa.service.ApiClientService;
import ru.modulkassa.util.ApiHelperUtil;
import ru.modulkassa.util.AssertUtil;
import ru.modulkassa.util.FakerUtil;
import ru.modulkassa.util.HelperUtil;
import ui.base.UserBaseUITest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ContragentUITest extends UserBaseUITest {

    protected RetailPoint retailPoint;

    @Override
    @BeforeEach
    @Description("Создание точки продаж")
    public void setUp() {
        super.setUp();
        retailPoint = ApiHelperUtil.createBlankRetailPoint(user);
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
        String cashierName = FakerUtil.generateRandomUserFullName();
        String password = FakerUtil.generateContragentPassword();
        String position = FakerUtil.generatePosition();
        String inn = FakerUtil.generateRandomIndividualInn();
        String kpp = FakerUtil.generateKPP();
        String address = FakerUtil.generateRandomAddress();
        String phone = FakerUtil.generatePhoneNumber("8");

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
                        ContragentRole.CASHIER, ContragentRole.CUSTOMER, ContragentRole.EMPLOYEE,
                        ContragentRole.ADMINISTRATOR, ContragentRole.SERVICE_PROVIDER, ContragentRole.PROVIDER
                )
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

        ContragentData actualData = ApiHelperUtil.getFirstContragent(user, retailPoint);

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(HelperUtil.isUuid(actualData.getCode())).isTrue();
            softly.assertThat(actualData.getName()).isEqualTo(cashierName);
            softly.assertThat(actualData.getPassword()).isEqualTo(password);
            softly.assertThat(actualData.getPosition()).isEqualTo(position);
            softly.assertThat(actualData.getInn()).isEqualTo(inn);
            softly.assertThat(actualData.getKpp()).isEqualTo(kpp);
            softly.assertThat(actualData.getAddress()).isEqualTo(address);
            softly.assertThat(actualData.getPhone()).isEqualTo(phone);
            softly.assertThat(actualData.getRoles()).isEqualTo(listRoles);
        });
    }
}
