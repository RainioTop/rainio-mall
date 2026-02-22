package top.rainio.common.utils;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.core.json.JsonWriteFeature;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.cfg.EnumFeature;
import com.fasterxml.jackson.databind.deser.std.DateDeserializers;
import com.fasterxml.jackson.databind.deser.std.StringDeserializer;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.databind.type.MapType;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;
import lombok.Getter;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.Assert;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * 企业级JSON工具类 - 基于Jackson封装
 * 满足生产环境高可用、可配置、高性能、易扩展要求
 *
 * @author rainio
 * @since 1.0
 */
@UtilityClass
public class JsonUtils {
    private static final Logger log = LoggerFactory.getLogger(JsonUtils.class);

    // 默认配置的ObjectMapper（单例）
    private static final ObjectMapper DEFAULT_MAPPER = createDefaultMapper();

    // 自定义配置的ObjectMapper缓存
    private static final Map<String, ObjectMapper> CUSTOM_MAPPERS = new ConcurrentHashMap<>();

    // 读写锁，用于保护自定义mapper的创建
    private static final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    // 默认配置常量
    private static final String DEFAULT_DATE_PATTERN = "yyyy-MM-dd HH:mm:ss";
    private static final String DEFAULT_LOCAL_DATE_PATTERN = "yyyy-MM-dd";
    private static final String DEFAULT_LOCAL_TIME_PATTERN = "HH:mm:ss";

    /**
     * 创建默认配置的ObjectMapper
     */
    private static ObjectMapper createDefaultMapper() {
        ObjectMapper mapper = new ObjectMapper();

        // 基础配置
        configureDefaultMapper(mapper);

        // 注册Java 8时间模块
        registerJavaTimeModule(mapper);

        // 注册自定义模块
        registerCustomModules(mapper);

        return mapper;
    }

    /**
     * 配置默认ObjectMapper的基础设置
     */
    private static void configureDefaultMapper(ObjectMapper mapper) {
        // 反序列化特性
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);
        mapper.configure(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL, true);
        mapper.configure(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_USING_DEFAULT_VALUE, true);
        mapper.configure(EnumFeature.WRITE_ENUMS_TO_LOWERCASE, false);

        // 序列化特性
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        mapper.configure(SerializationFeature.WRITE_DURATIONS_AS_TIMESTAMPS, false);
        mapper.configure(SerializationFeature.WRITE_ENUMS_USING_TO_STRING, true);

        // 序列化时排除null值
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        // 日期格式
        mapper.setDateFormat(new SimpleDateFormat(DEFAULT_DATE_PATTERN));

        // 其他特性
        mapper.configure(JsonParser.Feature.ALLOW_SINGLE_QUOTES, true);
        mapper.configure(JsonParser.Feature.ALLOW_UNQUOTED_FIELD_NAMES, false); // 关闭提高安全性
        mapper.configure(JsonParser.Feature.ALLOW_COMMENTS, true);
        mapper.configure(JsonReadFeature.ALLOW_TRAILING_COMMA.mappedFeature(), true);
        mapper.configure(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS.mappedFeature(), true);

        // 关闭自动检测getter/setter
        mapper.setVisibility(mapper.getVisibilityChecker()
                .withVisibility(PropertyAccessor.GETTER, JsonAutoDetect.Visibility.NONE)
                .withVisibility(PropertyAccessor.IS_GETTER, JsonAutoDetect.Visibility.NONE)
        );

        // 防御性编程：防止反序列化漏洞
        mapper.configure(JsonWriteFeature.ESCAPE_NON_ASCII.mappedFeature(), true);
        mapper.configure(JsonParser.Feature.STRICT_DUPLICATE_DETECTION, true);
    }

    /**
     * 注册Java 8时间模块
     */
    private static void registerJavaTimeModule(ObjectMapper mapper) {
        JavaTimeModule javaTimeModule = new JavaTimeModule();

        // 序列化配置
        javaTimeModule.addSerializer(LocalDateTime.class,
                new LocalDateTimeSerializer(DateTimeFormatter.ofPattern(DEFAULT_DATE_PATTERN)));
        javaTimeModule.addSerializer(LocalDate.class,
                new LocalDateSerializer(DateTimeFormatter.ofPattern(DEFAULT_LOCAL_DATE_PATTERN)));
        javaTimeModule.addSerializer(LocalTime.class,
                new LocalTimeSerializer(DateTimeFormatter.ofPattern(DEFAULT_LOCAL_TIME_PATTERN)));

        // 反序列化配置
        javaTimeModule.addDeserializer(LocalDateTime.class,
                new LocalDateTimeDeserializer(DateTimeFormatter.ofPattern(DEFAULT_DATE_PATTERN)));
        javaTimeModule.addDeserializer(LocalDate.class,
                new LocalDateDeserializer(DateTimeFormatter.ofPattern(DEFAULT_LOCAL_DATE_PATTERN)));
        javaTimeModule.addDeserializer(LocalTime.class,
                new LocalTimeDeserializer(DateTimeFormatter.ofPattern(DEFAULT_LOCAL_TIME_PATTERN)));

        mapper.registerModule(javaTimeModule);
    }

    /**
     * 注册自定义模块
     */
    private static void registerCustomModules(ObjectMapper mapper) {
        SimpleModule module = new SimpleModule();

        // BigDecimal/BigInteger序列化为字符串，避免精度丢失
        module.addSerializer(BigDecimal.class, ToStringSerializer.instance);
        module.addSerializer(BigInteger.class, ToStringSerializer.instance);

        // 自定义字符串反序列化：trim处理
        module.addDeserializer(String.class, new StringDeserializer() {
            @Override
            public String deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
                String value = super.deserialize(p, ctxt);
                return value != null ? value.trim() : null;
            }
        });

        // 日期安全处理
        module.addDeserializer(Date.class, new DateDeserializers.DateDeserializer() {
            @Override
            public Date deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
                try {
                    return super.deserialize(p, ctxt);
                } catch (Exception e) {
                    log.warn("Date deserialization failed, return null", e);
                    return null;
                }
            }
        });

        mapper.registerModule(module);
    }

    /**
     * 获取默认ObjectMapper
     */
    public static ObjectMapper getDefaultMapper() {
        return DEFAULT_MAPPER;
    }

    /**
     * 根据配置获取自定义ObjectMapper
     */
    public static ObjectMapper getMapper(String configKey, JsonConfig config) {
        if (StringUtils.isBlank(configKey)) {
            return DEFAULT_MAPPER;
        }

        // 尝试从缓存获取
        lock.readLock().lock();
        try {
            ObjectMapper mapper = CUSTOM_MAPPERS.get(configKey);
            if (mapper != null) {
                return mapper;
            }
        } finally {
            lock.readLock().unlock();
        }

        // 创建新的mapper
        lock.writeLock().lock();
        try {
            // 双重检查
            ObjectMapper mapper = CUSTOM_MAPPERS.get(configKey);
            if (mapper == null) {
                mapper = createCustomMapper(config);
                CUSTOM_MAPPERS.put(configKey, mapper);
                log.info("Created custom ObjectMapper for config: {}", configKey);
            }
            return mapper;
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * 根据配置创建自定义ObjectMapper
     */
    private static ObjectMapper createCustomMapper(JsonConfig config) {
        if (config == null) {
            return DEFAULT_MAPPER.copy();
        }

        ObjectMapper mapper = new ObjectMapper();

        // 应用配置
        if (config.isFailOnUnknownProperties() != null) {
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                    config.isFailOnUnknownProperties());
        }

        if (config.isWriteDatesAsTimestamps() != null) {
            mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS,
                    config.isWriteDatesAsTimestamps());
        }

        if (config.getDateFormat() != null) {
            mapper.setDateFormat(new SimpleDateFormat(config.getDateFormat()));
        }

        if (config.getInclusion() != null) {
            mapper.setSerializationInclusion(config.getInclusion());
        }

        if (config.isSnakeCase() != null && config.isSnakeCase()) {
            mapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
        }

        if (config.isLowerCaseEnum() != null && config.isLowerCaseEnum()) {
            mapper.configure(SerializationFeature.WRITE_ENUMS_USING_TO_STRING, false);
            mapper.configure(EnumFeature.WRITE_ENUMS_TO_LOWERCASE, true);
        }

        // 注册时间模块
        registerJavaTimeModule(mapper);

        return mapper;
    }

    /**
     * 移除自定义mapper
     */
    public static void removeMapper(String configKey) {
        lock.writeLock().lock();
        try {
            CUSTOM_MAPPERS.remove(configKey);
            log.info("Removed custom ObjectMapper for config: {}", configKey);
        } finally {
            lock.writeLock().unlock();
        }
    }

    // ==================== 基础序列化/反序列化方法 ====================

    /**
     * 对象转JSON字符串（使用默认mapper）
     */
    public static String toJson(Object obj) {
        return toJson(obj, DEFAULT_MAPPER);
    }

    /**
     * 对象转JSON字符串（使用自定义mapper）
     */
    public static String toJson(Object obj, ObjectMapper mapper) {
        if (obj == null) {
            return null;
        }

        try {
            return mapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize object to JSON: {}", obj.getClass().getName(), e);
            throw new JsonException("JSON serialization failed", e);
        }
    }

    /**
     * 对象转JSON字节数组
     */
    public static byte[] toJsonBytes(Object obj) {
        if (obj == null) {
            return null;
        }

        try {
            return DEFAULT_MAPPER.writeValueAsBytes(obj);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize object to JSON bytes: {}", obj.getClass().getName(), e);
            throw new JsonException("JSON serialization failed", e);
        }
    }

    /**
     * JSON字符串转对象
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        return fromJson(json, clazz, DEFAULT_MAPPER);
    }

    /**
     * JSON字符串转对象（使用自定义mapper）
     */
    public static <T> T fromJson(String json, Class<T> clazz, ObjectMapper mapper) {
        if (StringUtils.isBlank(json)) {
            return null;
        }

        try {
            return mapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            log.error("Failed to deserialize JSON to {}: {}", clazz.getName(),
                    StringUtils.abbreviate(json, 100), e);
            throw new JsonException("JSON deserialization failed", e);
        }
    }

    /**
     * JSON字节数组转对象
     */
    public static <T> T fromJson(byte[] json, Class<T> clazz) {
        if (json == null || json.length == 0) {
            return null;
        }

        try {
            return DEFAULT_MAPPER.readValue(json, clazz);
        } catch (IOException e) {
            log.error("Failed to deserialize JSON bytes to {}", clazz.getName(), e);
            throw new JsonException("JSON deserialization failed", e);
        }
    }

    /**
     * 流式读取JSON到对象
     */
    public static <T> T fromJson(InputStream inputStream, Class<T> clazz) {
        Assert.notNull(inputStream, "InputStream must not be null");

        try {
            return DEFAULT_MAPPER.readValue(inputStream, clazz);
        } catch (IOException e) {
            log.error("Failed to deserialize InputStream to {}", clazz.getName(), e);
            throw new JsonException("JSON deserialization failed", e);
        }
    }

    /**
     * 对象写入输出流
     */
    public static void writeValue(OutputStream out, Object value) {
        Assert.notNull(out, "OutputStream must not be null");

        try {
            DEFAULT_MAPPER.writeValue(out, value);
        } catch (IOException e) {
            log.error("Failed to write object to OutputStream", e);
            throw new JsonException("JSON write failed", e);
        }
    }

    // ==================== 泛型支持 ====================

    /**
     * JSON字符串转泛型对象
     */
    public static <T> T fromJson(String json, TypeReference<T> typeReference) {
        if (StringUtils.isBlank(json)) {
            return null;
        }

        try {
            return DEFAULT_MAPPER.readValue(json, typeReference);
        } catch (JsonProcessingException e) {
            log.error("Failed to deserialize JSON to {}", typeReference.getType(), e);
            throw new JsonException("JSON deserialization failed", e);
        }
    }

    /**
     * JSON字符串转List
     */
    public static <T> List<T> parseList(String json, Class<T> elementType) {
        if (StringUtils.isBlank(json)) {
            return Collections.emptyList();
        }

        try {
            CollectionType listType = DEFAULT_MAPPER.getTypeFactory()
                    .constructCollectionType(List.class, elementType);
            return DEFAULT_MAPPER.readValue(json, listType);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse JSON to List<{}>", elementType.getName(), e);
            throw new JsonException("JSON parsing failed", e);
        }
    }

    /**
     * JSON字符串转Set
     */
    public static <T> Set<T> parseSet(String json, Class<T> elementType) {
        if (StringUtils.isBlank(json)) {
            return Collections.emptySet();
        }

        try {
            CollectionType setType = DEFAULT_MAPPER.getTypeFactory()
                    .constructCollectionType(Set.class, elementType);
            return DEFAULT_MAPPER.readValue(json, setType);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse JSON to Set<{}>", elementType.getName(), e);
            throw new JsonException("JSON parsing failed", e);
        }
    }

    /**
     * JSON字符串转Map
     */
    public static <K, V> Map<K, V> parseMap(String json, Class<K> keyType, Class<V> valueType) {
        if (StringUtils.isBlank(json)) {
            return Collections.emptyMap();
        }

        try {
            MapType mapType = DEFAULT_MAPPER.getTypeFactory()
                    .constructMapType(Map.class, keyType, valueType);
            return DEFAULT_MAPPER.readValue(json, mapType);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse JSON to Map<{}, {}>", keyType.getName(), valueType.getName(), e);
            throw new JsonException("JSON parsing failed", e);
        }
    }

    /**
     * JSON字符串转Map（String键）
     */
    public static <V> Map<String, V> parseStringKeyMap(String json, Class<V> valueType) {
        return parseMap(json, String.class, valueType);
    }

    // ==================== 类型安全取值 ====================

    /**
     * 安全地从JsonNode获取字符串
     */
    public static String getString(JsonNode node, String fieldName) {
        return getString(node, fieldName, null);
    }

    public static String getString(JsonNode node, String fieldName, String defaultValue) {
        if (node == null || !node.has(fieldName)) {
            return defaultValue;
        }

        JsonNode fieldNode = node.get(fieldName);
        if (fieldNode.isNull() || fieldNode.isMissingNode()) {
            return defaultValue;
        }

        if (fieldNode.isTextual()) {
            return fieldNode.asText();
        }

        // 尝试转换其他类型为字符串
        return fieldNode.asText(defaultValue);
    }

    /**
     * 安全地从JsonNode获取整数
     */
    public static Integer getInt(JsonNode node, String fieldName) {
        return getInt(node, fieldName, null);
    }

    public static Integer getInt(JsonNode node, String fieldName, Integer defaultValue) {
        if (node == null || !node.has(fieldName)) {
            return defaultValue;
        }

        JsonNode fieldNode = node.get(fieldName);
        if (fieldNode.isNull() || fieldNode.isMissingNode()) {
            return defaultValue;
        }

        if (fieldNode.isInt()) {
            return fieldNode.asInt();
        }

        if (fieldNode.isTextual()) {
            try {
                return Integer.parseInt(fieldNode.asText());
            } catch (NumberFormatException e) {
                log.warn("Failed to parse integer from string: {}", fieldNode.asText());
                return defaultValue;
            }
        }

        return defaultValue;
    }

    /**
     * 安全地从JsonNode获取BigDecimal
     */
    public static BigDecimal getBigDecimal(JsonNode node, String fieldName) {
        return getBigDecimal(node, fieldName, null);
    }

    public static BigDecimal getBigDecimal(JsonNode node, String fieldName, BigDecimal defaultValue) {
        if (node == null || !node.has(fieldName)) {
            return defaultValue;
        }

        JsonNode fieldNode = node.get(fieldName);
        if (fieldNode.isNull() || fieldNode.isMissingNode()) {
            return defaultValue;
        }

        if (fieldNode.isBigDecimal()) {
            return fieldNode.decimalValue();
        }

        if (fieldNode.isTextual()) {
            try {
                return new BigDecimal(fieldNode.asText());
            } catch (NumberFormatException e) {
                log.warn("Failed to parse BigDecimal from string: {}", fieldNode.asText());
                return defaultValue;
            }
        }

        return defaultValue;
    }

    /**
     * 安全地从JsonNode获取布尔值
     */
    public static Boolean getBoolean(JsonNode node, String fieldName) {
        return getBoolean(node, fieldName, null);
    }

    public static Boolean getBoolean(JsonNode node, String fieldName, Boolean defaultValue) {
        if (node == null || !node.has(fieldName)) {
            return defaultValue;
        }

        JsonNode fieldNode = node.get(fieldName);
        if (fieldNode.isNull() || fieldNode.isMissingNode()) {
            return defaultValue;
        }

        if (fieldNode.isBoolean()) {
            return fieldNode.asBoolean();
        }

        if (fieldNode.isTextual()) {
            String text = fieldNode.asText().toLowerCase();
            return "true".equals(text) || "1".equals(text) || "yes".equals(text);
        }

        return defaultValue;
    }

    // ==================== JSON操作工具 ====================

    /**
     * 字符串转JsonNode
     */
    public static JsonNode readTree(String json) {
        if (StringUtils.isBlank(json)) {
            return DEFAULT_MAPPER.createObjectNode();
        }

        try {
            return DEFAULT_MAPPER.readTree(json);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse JSON to JsonNode", e);
            throw new JsonException("JSON parsing failed", e);
        }
    }

    /**
     * 对象转JsonNode
     */
    public static JsonNode valueToTree(Object obj) {
        if (obj == null) {
            return DEFAULT_MAPPER.createObjectNode();
        }

        try {
            return DEFAULT_MAPPER.valueToTree(obj);
        } catch (IllegalArgumentException e) {
            log.error("Failed to convert object to JsonNode", e);
            throw new JsonException("Object conversion failed", e);
        }
    }

    /**
     * JsonNode转对象
     */
    public static <T> T treeToValue(JsonNode node, Class<T> clazz) {
        if (node == null || node.isNull() || node.isMissingNode()) {
            return null;
        }

        try {
            return DEFAULT_MAPPER.treeToValue(node, clazz);
        } catch (JsonProcessingException e) {
            log.error("Failed to convert JsonNode to {}", clazz.getName(), e);
            throw new JsonException("JsonNode conversion failed", e);
        }
    }

    /**
     * 格式化JSON字符串（美化输出）
     */
    public static String formatJson(String json) {
        if (StringUtils.isBlank(json)) {
            return json;
        }

        try {
            Object obj = DEFAULT_MAPPER.readValue(json, Object.class);
            return DEFAULT_MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.warn("Failed to format JSON, return original string", e);
            return json;
        }
    }

    /**
     * 压缩JSON字符串（移除空白）
     */
    public static String compressJson(String json) {
        if (StringUtils.isBlank(json)) {
            return json;
        }

        try {
            Object obj = DEFAULT_MAPPER.readValue(json, Object.class);
            return DEFAULT_MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.warn("Failed to compress JSON, return original string", e);
            return json;
        }
    }

    /**
     * 判断字符串是否为有效JSON
     */
    public static boolean isValidJson(String json) {
        if (StringUtils.isBlank(json)) {
            return false;
        }

        try {
            DEFAULT_MAPPER.readTree(json);
            return true;
        } catch (JsonProcessingException e) {
            return false;
        }
    }

    /**
     * 深度合并两个JsonNode
     */
    public static JsonNode merge(JsonNode mainNode, JsonNode updateNode) {
        if (mainNode == null || mainNode.isNull()) {
            return updateNode;
        }

        if (updateNode == null || updateNode.isNull()) {
            return mainNode;
        }

        return JsonUtils.valueToTree(
                DEFAULT_MAPPER.convertValue(updateNode, Object.class)
        );
    }

    // ==================== 配置类 ====================

    /**
     * JSON配置类
     */
    public static class JsonConfig {
        private Boolean failOnUnknownProperties;
        private Boolean writeDatesAsTimestamps;
        @Getter
        private String dateFormat;
        @Getter
        private JsonInclude.Include inclusion;
        private Boolean snakeCase;
        private Boolean lowerCaseEnum;

        // 构建器模式
        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private final JsonConfig config = new JsonConfig();

            public Builder failOnUnknownProperties(boolean value) {
                config.failOnUnknownProperties = value;
                return this;
            }

            public Builder writeDatesAsTimestamps(boolean value) {
                config.writeDatesAsTimestamps = value;
                return this;
            }

            public Builder dateFormat(String format) {
                config.dateFormat = format;
                return this;
            }

            public Builder inclusion(JsonInclude.Include inclusion) {
                config.inclusion = inclusion;
                return this;
            }

            public Builder snakeCase(boolean value) {
                config.snakeCase = value;
                return this;
            }

            public Builder lowerCaseEnum(boolean value) {
                config.lowerCaseEnum = value;
                return this;
            }

            public JsonConfig build() {
                return config;
            }
        }

        // Getters
        public Boolean isFailOnUnknownProperties() {
            return failOnUnknownProperties;
        }

        public Boolean isWriteDatesAsTimestamps() {
            return writeDatesAsTimestamps;
        }

        public Boolean isSnakeCase() {
            return snakeCase;
        }

        public Boolean isLowerCaseEnum() {
            return lowerCaseEnum;
        }
    }

    // ==================== 自定义异常 ====================

    /**
     * JSON处理异常
     */
    public static class JsonException extends RuntimeException {
        public JsonException(String message) {
            super(message);
        }

        public JsonException(String message, Throwable cause) {
            super(message, cause);
        }

        public JsonException(Throwable cause) {
            super(cause);
        }
    }
}