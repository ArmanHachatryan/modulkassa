package ui.base;

import io.qameta.allure.Description;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import ru.modulkassa.dto.request.User;
import ru.modulkassa.util.ApiHandlerUtil;

abstract public class UserBaseUITest extends BaseUITest {

    protected User user;

    @Override
    @BeforeEach
    @Description("Создание аккаунта пользователя")
    public void setUp() {
        super.setUp();
        user = ApiHandlerUtil.createUser();
    }

    @Override
    @AfterEach
    @Description("Удаление аккаунта пользователя")
    public void tearDown() {
        ApiHandlerUtil.deleteUser(user);
        super.tearDown();
    }
}
