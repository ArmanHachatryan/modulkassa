package api.base;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.modulkassa.dto.request.UserDTO;

import static ru.modulkassa.common.api.HttpStatus.SUCCESS;
import static ru.modulkassa.service.ApiClientService.deleteUser;
import static ru.modulkassa.service.ApiClientService.registerUser;
import static ru.modulkassa.util.DTODataGeneratorUtil.getRandomUserDTO;

abstract public class UserBaseAPITest {

    private static final Logger logger = LoggerFactory.getLogger(UserBaseAPITest.class);
    protected UserDTO user = getRandomUserDTO();

    @BeforeEach
    public void setUp() {
        registerUser(user, SUCCESS);
        logger.info("Created, userEmail=" + user.getEmail() + " password=" + user.getPassword());
    }

    @AfterEach
    public void tearDown() {
        deleteUser(user, SUCCESS);
        logger.info("Deleted user" + user.getEmail());
    }
}
