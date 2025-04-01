package api.base;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import ru.modulkassa.dto.request.User;
import ru.modulkassa.util.ApiHelperUtil;

abstract public class UserBaseAPITest {

    protected User user;

    @BeforeEach
    public void setUp() {
        user = ApiHelperUtil.createUser();
    }

    @AfterEach
    public void tearDown() {
        ApiHelperUtil.deleteUser(user);
    }
}
