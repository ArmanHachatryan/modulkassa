package ru.modulkassa.database.entity;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Property;
import lombok.Data;

import java.util.List;

@Data
@Entity("user")
public class UserEntity {

	@Id
	private String id;
	private String userFullName;
	private String userCompanyName;
	private String phone;
	private DateTimeInfoEntity creationDate;
	private String email;
	private String passwordHash;
	private String activationToken;
	private boolean activated;
	private boolean blocked;
	private Integer failedLoginCounter;
	private String plan;
	private boolean isChangePasswordRequired;
	private String companyId;
	private List<String> roles;
	private String vendorId;
	@Property("_class")
	private String className;
}