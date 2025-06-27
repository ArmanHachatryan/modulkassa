package ru.modulkassa.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;

public class JsonParser {
	private static final ObjectMapper mapper = new ObjectMapper();

	public static JsonNode pars(String filePath, String root, String path) {
		try {
			JsonNode file = mapper.readTree(new File(filePath));
			return file.path(root).path(path);
		} catch (IOException e) {
			throw new RuntimeException("Не удалось загрузить " + filePath, e);
		}
	}
}
