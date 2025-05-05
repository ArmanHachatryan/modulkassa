package ui.tests.contragents;

import io.qameta.allure.Description;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.common.constants.ContragentRoles;
import ru.modulkassa.page.ContragentPage;
import ru.modulkassa.page.SignInPage;
import ru.modulkassa.util.ApiHelperUtil;
import ui.base.UserBaseUITest;

public class ContragentUITest extends UserBaseUITest {

    @Override
    @BeforeEach
    @Description("Создание точки продаж")
    public void setUp() {
        super.setUp();
        ApiHelperUtil.createBlankRetailPoint(user);
    }

    @Test
    @Description("После создания точки продаж по дефолту уже создано 6 контрагентов")
    public void contragentsCreatedByDefaultAfterCreatingRetailPointTest() {
        Integer expectedContragentCount = 6;
        new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopup()
                .clickJoyRideCloseButton()
                .clickContragentsNavButton()
                .checkTitle()
                .checkContragentCounter(expectedContragentCount);
    }

    @Test
    @Description("Проверка переключателя 'показывать только кассиров'")
    public void switchToggleShowOnlyCashiersTest() {
        Integer expectedContragentCount = 1;
        Integer row = 1;
        String role = ContragentRoles.CASHIER.getRuName();

        ContragentPage contragentPage = new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopup()
                .clickJoyRideCloseButton()
                .clickContragentsNavButton()
                .switchToggle()
                .checkContragentCounter(expectedContragentCount);

        Assertions.assertThat(contragentPage.getContragentRoleFromRaw(row)).isEqualTo(role);
    }

    @Test
    @Description("Удалить всех контрагентов с помощью выделения чекбоксов")
    public void deleteAllContragentsTest() {
        Integer expectedSelectedForDeleteCount = 6;
        new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopup()
                .clickJoyRideCloseButton()
                .clickContragentsNavButton()
                .clickChooseAllCheckBox()
                .checkSelectedForDeleteCount(expectedSelectedForDeleteCount)
                .clickDeleteSelectedButton()
                .clickAcceptDeleteButton()
                .checkDeleteSelectedNotification()
                .checkHasNoOneContragent();
    }
}
