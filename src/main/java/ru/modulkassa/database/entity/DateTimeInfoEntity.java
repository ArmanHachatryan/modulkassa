package ru.modulkassa.database.entity;

import dev.morphia.annotations.Entity;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity("user")
public class DateTimeInfoEntity {

	private LocalDateTime utcDateTime;
	private LocalDateTime localDateTime;
	private String timezone;
}