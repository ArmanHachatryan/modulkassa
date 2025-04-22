package api.base;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import ru.modulkassa.common.constants.Role;
import ru.modulkassa.dto.request.User;
import ru.modulkassa.util.ApiHelperUtil;

abstract public class UserAdminBaseAPITest extends UserBaseAPITest {

    protected User admin;

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        admin = ApiHelperUtil.createUser(Role.ADMIN, Role.APIUSER);
    }

    @Override
    @AfterEach
    public void tearDown() {
        ApiHelperUtil.deleteUser(admin);
        super.tearDown();
    }
}
