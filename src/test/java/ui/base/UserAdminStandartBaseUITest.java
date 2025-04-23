package ui.base;

import io.qameta.allure.Description;
import org.junit.jupiter.api.BeforeEach;
import ru.modulkassa.util.ApiHelperUtil;

abstract public class UserAdminStandartBaseUITest extends UserAdminBaseUITest {

    @Override
    @BeforeEach
    @Description("Присвоение пользователю тарифа Стандарт")
    public void setUp() {
        super.setUp();
        ApiHelperUtil.giveUserTariffStandart(user, admin);
    }
}
