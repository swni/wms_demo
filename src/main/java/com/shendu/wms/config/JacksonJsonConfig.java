package com.shendu.wms.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.module.paramnames.ParameterNamesModule;
import org.springframework.boot.json.JacksonJsonParser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.text.SimpleDateFormat;
import java.util.TimeZone;

/**
 * @author shaowei
 */
@Configuration
public class JacksonJsonConfig {


    @Bean
    public ObjectMapper getObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new ParameterNamesModule());
        mapper.registerModule(new JavaTimeModule());
        mapper.enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION);
        mapper.enable(DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY);
        mapper.setTimeZone(TimeZone.getDefault()); // 设置默认时区
        mapper.setSerializationInclusion(JsonInclude.Include.ALWAYS); // 序列化的时候序列对象的所有属性
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false); // 反序列化的时候如果多了其他属性,不抛出异常
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false); // 如果是空对象的时候,不抛异常
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false); // 取消时间的转化格式,默认是时间戳,可以取消,同时需要设置要表现的时间格式
        mapper.configure(DeserializationFeature.ACCEPT_FLOAT_AS_INT, false);
        mapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        return mapper;
    }

    @Bean
    public JacksonJsonParser jacksonJsonParser(ObjectMapper mapper) {
        return new JacksonJsonParser(mapper);
    }
}
