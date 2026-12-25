package com.Uber.matchingservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class MatchingServiceApplication {

    public static void main(String[] args) {
        applyKafkaSecurityEnv();
        SpringApplication.run(MatchingServiceApplication.class, args);
    }

    /** Upstash Kafka needs SASL_SSL + SCRAM; only applied when credentials are set. */
    static void applyKafkaSecurityEnv() {
        String user = System.getenv("KAFKA_USERNAME");
        String pass = System.getenv("KAFKA_PASSWORD");
        if (user != null && !user.isBlank() && pass != null && !pass.isBlank()) {
            System.setProperty("spring.kafka.properties.security.protocol",
                    envOr("KAFKA_SECURITY_PROTOCOL", "SASL_SSL"));
            System.setProperty("spring.kafka.properties.sasl.mechanism",
                    envOr("KAFKA_SASL_MECHANISM", "SCRAM-SHA-256"));
            System.setProperty("spring.kafka.properties.sasl.jaas.config",
                    "org.apache.kafka.common.security.scram.ScramLoginModule required username=\""
                            + user + "\" password=\"" + pass + "\";");
        }
    }

    private static String envOr(String key, String fallback) {
        String v = System.getenv(key);
        return (v == null || v.isBlank()) ? fallback : v;
    }
}
