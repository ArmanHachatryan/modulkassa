package ui.base;

import io.qameta.allure.Description;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import ru.modulkassa.apiClient.UserApiClient;
import ru.modulkassa.apiDto.user.User;

abstract public class UserBaseUITest extends BaseUITest {

	protected User user;

	@Override
	@BeforeEach
	@Description("Создание аккаунта пользователя")
	public void setUp() {
		super.setUp();
		user = UserApiClient.createUser();
	}

	@Override
	@AfterEach
	@Description("Удаление аккаунта пользователя")
	public void tearDown() {
		UserApiClient.deleteUser(user);
		super.tearDown();
	}
}
