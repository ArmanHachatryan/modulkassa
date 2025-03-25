package api.base;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.modulkassa.dto.request.UserDTO;

import static ru.modulkassa.common.api.HttpStatus.SUCCESS;
import static ru.modulkassa.common.api.Role.ADMIN;
import static ru.modulkassa.common.api.Role.APIUSER;
import static ru.modulkassa.service.ApiClientService.deleteUser;
import static ru.modulkassa.service.ApiClientService.registerUser;
import static ru.modulkassa.service.MongoDatabaseService.setRoles;
import static ru.modulkassa.util.DTODataGeneratorUtil.getRandomUserDTO;

abstract public class UserAdminBaseAPITest extends UserBaseAPITest {

    private static final Logger logger = LoggerFactory.getLogger(UserAdminBaseAPITest.class);
    protected UserDTO admin = getRandomUserDTO();

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        registerUser(admin, SUCCESS);
        String roles = setRoles(admin.getEmail(), ADMIN, APIUSER);
        logger.info("Created admin, email=" + admin.getEmail() + " password=" + admin.getPassword() + " roles=" + roles);
    }

    @Override
    @AfterEach
    public void tearDown() {
        deleteUser(admin, SUCCESS);
        logger.info("Deleted admin " + admin.getEmail());
        super.tearDown();
    }
}
