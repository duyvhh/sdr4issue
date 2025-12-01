package com.duyvhh.sdr4test;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisClientConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.type.TypeFactory;

import java.io.Serializable;
import java.time.Duration;

@Configuration
public class Config {

    /**
     * This template does not work for Jackson3.
     * Passing DTO class to JacksonJsonRedisSerializer causes deserialization to stop working.
     * All fields in the target DTO, which is SessionToken in this case, are deserialized as null
     */
    @Bean
    public RedisTemplate<String, SessionToken> jacksonRedisTemplate1() {
        RedisTemplate<String, SessionToken> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(jedisConnectionFactory());
        redisTemplate.setKeySerializer(new StringRedisSerializer());

        // passing DTO class to JacksonJsonRedisSerializer
        redisTemplate.setValueSerializer(new JacksonJsonRedisSerializer<>(initMapper(), SessionToken.class));

        return redisTemplate;
    }

    /**
     * This template works with Jackson3, by constructing type from DTO class
     * TypeFactory.createDefaultInstance().constructType(SessionToken.class)
     */
    @Bean
    public RedisTemplate<String, SessionToken> jacksonRedisTemplate2() {
        RedisTemplate<String, SessionToken> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(jedisConnectionFactory());
        redisTemplate.setKeySerializer(new StringRedisSerializer());

        // this is the difference
        redisTemplate.setValueSerializer(new JacksonJsonRedisSerializer<>(initMapper(),
                TypeFactory.createDefaultInstance().constructType(SessionToken.class)));
        return redisTemplate;
    }

    @Bean
    public RedisConnectionFactory jedisConnectionFactory() {
        RedisStandaloneConfiguration redisStandaloneConfiguration = new RedisStandaloneConfiguration("localhost",
                6379);

        JedisClientConfiguration jedisConfig = JedisClientConfiguration.builder().connectTimeout(Duration.ofMillis(4000))
                .readTimeout(Duration.ofMillis(4000)).build();

        return new JedisConnectionFactory(redisStandaloneConfiguration, jedisConfig);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SessionToken implements Serializable {

        public String userUuid;

        private SessionToken() {
        }

        public SessionToken(String userUuid) {
            this();
            this.userUuid = userUuid;
        }
    }

    public static JsonMapper initMapper() {
        JsonMapper.Builder mapperBuilder = JsonMapper.builder();

        mapperBuilder.findAndAddModules();
        mapperBuilder.disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES);
        mapperBuilder.disable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

        mapperBuilder.changeDefaultVisibility(vc ->
                vc.withVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY)
        );

        mapperBuilder.changeDefaultPropertyInclusion(incl -> incl.withValueInclusion(JsonInclude.Include.NON_NULL));

        return mapperBuilder.build();
    }
}
