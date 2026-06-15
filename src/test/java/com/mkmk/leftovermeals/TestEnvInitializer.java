package com.mkmk.leftovermeals;

import io.github.cdimascio.dotenv.Dotenv;
import org.flywaydb.core.Flyway;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.MapPropertySource;

import java.util.HashMap;
import java.util.Map;

public class TestEnvInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {
    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {
        try {
            Dotenv dotenv = Dotenv.load();
            Map<String, Object> envProps = new HashMap<>();
            
            String host = dotenv.get("DB_HOST");
            String port = dotenv.get("DB_PORT");
            String name = dotenv.get("DB_NAME");
            String user = dotenv.get("DB_USER");
            String pass = dotenv.get("DB_PASS");

            if (host != null) envProps.put("DB_HOST", host);
            if (port != null) envProps.put("DB_PORT", port);
            if (name != null) envProps.put("DB_NAME", name);
            if (user != null) envProps.put("DB_USER", user);
            if (pass != null) envProps.put("DB_PASS", pass);

            applicationContext.getEnvironment().getPropertySources().addFirst(
                    new MapPropertySource("dotenvProperties", envProps)
            );

            // Trigger Flyway manual migration for tests
            if (host != null && port != null && name != null && user != null) {
                String jdbcUrl = String.format("jdbc:postgresql://%s:%s/%s", host, port, name);
                System.out.println("🚀 Triggering manual Flyway migration for tests on " + jdbcUrl + " ...");
                Flyway flyway = Flyway.configure()
                        .dataSource(jdbcUrl, user, pass)
                        .locations("classpath:db/migration")
                        .baselineOnMigrate(true)
                        .load();
                flyway.migrate();
                System.out.println("✅ Test Flyway migration completed successfully!");
            }
        } catch (Exception e) {
            System.err.println("⚠️ Failed to load .env or run Flyway for tests: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
