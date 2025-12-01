package com.duyvhh.sdr4test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.redis.core.RedisTemplate;
import redis.clients.jedis.Jedis;

@SpringBootApplication
public class Main implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Override
    public void run(String... args) {
        prepareData();

        Config.SessionToken ss1 = jacksonRedisTemplate1.boundValueOps(SS_KEY).get();
        System.out.println("userUuid from jacksonRedisTemplate1: " + ss1.userUuid); // is null

        Config.SessionToken ss2 = jacksonRedisTemplate2.boundValueOps(SS_KEY).get();
        System.out.println("userUuid from jacksonRedisTemplate2: " + ss2.userUuid); // has value
    }

    private void prepareData() {
        try (Jedis jedis = new Jedis("localhost", 6379)) {
            Config.SessionToken token = new Config.SessionToken("user-test");
            jedis.setex(SS_KEY, 300, Config.initMapper().writeValueAsString(token));
        }
    }

    private static final String SS_KEY = "session:123";

    @Autowired
    private RedisTemplate<String, Config.SessionToken> jacksonRedisTemplate1;

    @Autowired
    private RedisTemplate<String, Config.SessionToken> jacksonRedisTemplate2;
}
