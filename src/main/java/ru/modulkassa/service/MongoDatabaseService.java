package ru.modulkassa.service;

import com.mongodb.client.MongoClients;
import dev.morphia.Datastore;
import dev.morphia.Morphia;
import org.bson.Document;
import ru.modulkassa.common.constants.Role;
import ru.modulkassa.entity.UserEntity;

import static ru.modulkassa.common.Environment.DATABASE_NAME;
import static ru.modulkassa.common.Environment.MONGODB_CONNECTION_URL;

public class MongoDatabaseService {
    private final static Datastore datastore = Morphia
            .createDatastore(MongoClients.create(MONGODB_CONNECTION_URL), DATABASE_NAME);

    public static String setRoles(String email, Role ... roles) {
        UserEntity user = datastore.getCollection(UserEntity.class).find().filter(new Document("email", email)).first();
        if (user != null) {
            for (Role role : roles) {
                user.getRoles().add(role.getName());
                datastore.save(user);
            }
        } else {
            throw new IllegalArgumentException("User with email " + email + " not found in MongoDb");
        }
        return user.getRoles().toString();
    }
}
