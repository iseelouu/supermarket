package org.supermarket.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Обеспечивает сохранение и загрузку объектов в формате JSON.
 */
public class JsonStorage {

    private final ObjectMapper objectMapper;

    /**
     * Создаёт и настраивает объект для работы с JSON.
     */
    public JsonStorage() {
        this.objectMapper = new ObjectMapper();

        objectMapper.registerModule(new JavaTimeModule());

        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

        objectMapper.enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES);

        objectMapper.enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES);
    }

    /**
     * Сохраняет объект в JSON-файл.
     *
     * @param path путь к файлу
     * @param data сохраняемый объект
     * @throws IOException если возникла ошибка записи
     */
    public void save(Path path, Object data) throws IOException {
        objectMapper.writeValue(path.toFile(), data);
    }

    /**
     * Загружает объект из JSON-файла.
     *
     * @param path путь к файлу
     * @param type класс загружаемого объекта
     * @param <T> тип загружаемого объекта
     * @return загруженный объект
     * @throws IOException если возникла ошибка чтения
     */
    public <T> T load(Path path, Class<T> type) throws IOException {
        return objectMapper.readValue(path.toFile(), type);
    }
}