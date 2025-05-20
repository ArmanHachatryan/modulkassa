package api.base;

import io.qameta.allure.Description;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import ru.modulkassa.dto.request.User;
import ru.modulkassa.util.ApiHandlerUtil;

abstract public class UserBaseAPITest {

    protected User user;

    @BeforeEach
    @Description("Создание аккаунта пользователя")
    public void setUp() {
        user = ApiHandlerUtil.createUser();
    }

    @AfterEach
    @Description("Удаление аккаунта пользователя")
    public void tearDown() {
        ApiHandlerUtil.deleteUser(user);
    }
}
