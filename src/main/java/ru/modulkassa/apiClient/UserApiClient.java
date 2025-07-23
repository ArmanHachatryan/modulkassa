package ru.modulkassa.apiClient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.modulkassa.apiDto.user.User;
import ru.modulkassa.apiService.UserService;
import ru.modulkassa.common.constants.Role;
import ru.modulkassa.database.MongoDatabaseService;

import static ru.modulkassa.apiFixture.UserFixture.getTariff;
import static ru.modulkassa.apiFixture.UserFixture.getUser;
import static ru.modulkassa.apiService.UserService.changeUserTariff;
import static ru.modulkassa.common.constants.HttpStatus.SUCCESS;
import static ru.modulkassa.common.constants.TariffType.STANDART;

public class UserApiClient {

	private static final Logger logger = LoggerFactory.getLogger(UserApiClient.class);

	public static User createUser() {
		User user = getUser();
		UserService.registerUser(user, SUCCESS);
		logger.info("Created account, email=" + user.getEmail() + " password=" + user.getPassword());
		return user;
	}

	public static User createUser(Role... roles) {
		User user = createUser();
		String userRoles = MongoDatabaseService.setRoles(user.getEmail(), roles);
		logger.info("For " + user.getEmail() + " added roles=" + userRoles);
		return user;
	}

	public static void deleteUser(User user) {
		UserService.deleteUser(user, SUCCESS);
		logger.info("Deleted account=" + user.getEmail());
	}

	public static void giveUserTariffStandart(User user, User admin) {
		changeUserTariff(getTariff(STANDART), user, admin, SUCCESS);
		logger.info(user.getEmail() + " tariff=" + STANDART);
	}
}
