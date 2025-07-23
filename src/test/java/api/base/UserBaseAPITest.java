package api.base;

import io.qameta.allure.Description;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import ru.modulkassa.apiClient.UserApiClient;
import ru.modulkassa.apiDto.user.User;

abstract public class UserBaseAPITest extends BaseApiTest {

	protected User user;

	@BeforeEach
	@Description("Создание аккаунта пользователя")
	public void setUp() {
		super.setUp();
		user = UserApiClient.createUser();
	}

	@AfterEach
	@Description("Удаление аккаунта пользователя")
	public void tearDown() {
		UserApiClient.deleteUser(user);
	}
}
