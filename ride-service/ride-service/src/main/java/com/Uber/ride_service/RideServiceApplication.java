package com.Uber.ride_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.net.URI;

@SpringBootApplication
public class RideServiceApplication {

    public static void main(String[] args) {
        applyDatabaseUrlEnv();
        applyKafkaSecurityEnv();
        SpringApplication.run(RideServiceApplication.class, args);
    }

    /**
     * Render Postgres gives DATABASE_URL as postgres://user:pass@host:port/db
     * (not a JDBC URL). Convert it so the same build runs on Render Postgres
     * and on local MySQL (DB_URL=jdbc:mysql://...).
     */
    static void applyDatabaseUrlEnv() {
        String url = firstEnv("DATABASE_URL", "DB_URL");
        if (url == null || url.startsWith("jdbc:")) {
            return;
        }
        if (url.startsWith("postgres://") || url.startsWith("postgresql://")) {
            URI uri = URI.create(url);
            String jdbc = "jdbc:postgresql://" + uri.getHost()
                    + (uri.getPort() > 0 ? ":" + uri.getPort() : ":5432")
                    + uri.getPath() + "?sslmode=require";
            System.setProperty("spring.datasource.url", jdbc);
            System.setProperty("spring.datasource.driver-class-name", "org.postgresql.Driver");
            if (uri.getUserInfo() != null) {
                String[] creds = uri.getUserInfo().split(":", 2);
                System.setProperty("spring.datasource.username", creds[0]);
                if (creds.length > 1) {
                    System.setProperty("spring.datasource.password", creds[1]);
                }
            }
        }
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

    private static String firstEnv(String... keys) {
        for (String key : keys) {
            String v = System.getenv(key);
            if (v != null && !v.isBlank()) return v;
        }
        return null;
    }

    private static String envOr(String key, String fallback) {
        String v = System.getenv(key);
        return (v == null || v.isBlank()) ? fallback : v;
    }
}
