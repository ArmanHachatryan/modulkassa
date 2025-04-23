package ui.base;

import io.qameta.allure.Description;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import ru.modulkassa.dto.request.User;
import ru.modulkassa.util.ApiHelperUtil;

abstract public class UserBaseUITest extends BaseUITest {

    protected User user;

    @Override
    @BeforeEach
    @Description("Создание аккаунта пользователя")
    public void setUp() {
        super.setUp();
        user = ApiHelperUtil.createUser();
    }

    @Override
    @AfterEach
    @Description("Удаление аккаунта пользователя")
    public void tearDown() {
        ApiHelperUtil.deleteUser(user);
        super.tearDown();
    }
}
