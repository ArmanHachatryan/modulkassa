package ui.base;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import ru.modulkassa.dto.request.User;
import ru.modulkassa.util.ApiHelperUtil;

abstract public class UserAdminBaseUITest extends UserBaseUITest {

    protected User admin;

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        admin = ApiHelperUtil.createAdmin();
    }

    @Override
    @AfterEach
    public void tearDown() {
        ApiHelperUtil.deleteUser(admin);
        super.tearDown();
    }
}
