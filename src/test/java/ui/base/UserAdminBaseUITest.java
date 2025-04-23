package ui.base;

import io.qameta.allure.Description;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import ru.modulkassa.common.constants.Role;
import ru.modulkassa.dto.request.User;
import ru.modulkassa.util.ApiHelperUtil;

abstract public class UserAdminBaseUITest extends UserBaseUITest {

    protected User admin;

    @Override
    @BeforeEach
    @Description("Создание аккаунта администратора")
    public void setUp() {
        super.setUp();
        admin = ApiHelperUtil.createUser(Role.ADMIN, Role.APIUSER);
    }

    @Override
    @AfterEach
    @Description("Удаление аккаунта администратора")
    public void tearDown() {
        ApiHelperUtil.deleteUser(admin);
        super.tearDown();
    }
}
