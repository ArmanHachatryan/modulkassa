package ui.base;

import org.junit.jupiter.api.BeforeEach;
import ru.modulkassa.util.ApiHelperUtil;

abstract public class UserAdminStandartBaseUITest extends UserAdminBaseUITest {

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        ApiHelperUtil.giveUserTariffStandart(user, admin);
    }
}
