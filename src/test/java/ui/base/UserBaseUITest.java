package ui.base;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import ru.modulkassa.dto.request.User;
import ru.modulkassa.util.ApiHelperUtil;

abstract public class UserBaseUITest extends BaseUITest {

    protected User user;

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        user = ApiHelperUtil.createUser();
    }

    @Override
    @AfterEach
    public void tearDown() {
        ApiHelperUtil.deleteUser(user);
        super.tearDown();
    }
}
