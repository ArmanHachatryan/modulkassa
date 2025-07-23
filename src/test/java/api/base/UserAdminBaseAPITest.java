package api.base;

import io.qameta.allure.Description;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import ru.modulkassa.apiClient.UserApiClient;
import ru.modulkassa.apiDto.user.User;
import ru.modulkassa.common.constants.Role;

abstract public class UserAdminBaseAPITest extends UserBaseAPITest {

	protected User admin;

	@Override
	@BeforeEach
	@Description("Создание аккаунта администратора")
	public void setUp() {
		super.setUp();
		admin = UserApiClient.createUser(Role.ADMIN, Role.APIUSER);
	}

	@Override
	@AfterEach
	@Description("Удаление аккаунта администратора")
	public void tearDown() {
		UserApiClient.deleteUser(admin);
		super.tearDown();
	}
}
