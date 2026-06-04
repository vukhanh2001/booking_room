package com.base.cms;

import io.github.cdimascio.dotenv.Dotenv;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.boot.autoconfigure.data.elasticsearch.ElasticsearchDataAutoConfiguration;
import org.springframework.boot.autoconfigure.data.elasticsearch.ElasticsearchRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.data.elasticsearch.ReactiveElasticsearchRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.elasticsearch.ElasticsearchClientAutoConfiguration;
import org.springframework.boot.autoconfigure.elasticsearch.ElasticsearchRestClientAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

@SpringBootApplication(exclude = {
        ElasticsearchClientAutoConfiguration.class,
        ElasticsearchDataAutoConfiguration.class,
        ElasticsearchRepositoriesAutoConfiguration.class,
        ElasticsearchRestClientAutoConfiguration.class,
        ReactiveElasticsearchRepositoriesAutoConfiguration.class
})
@EnableAsync
@OpenAPIDefinition(info = @Info(title = "CMS API", version = "1.0.0", description = "CMS Application API Documentation"))
public class CmsApplication {

    public static void main(String[] args) {
        // Load environment variables from .env if present
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));

        // Disable Docker Compose support to avoid conflicts
        System.setProperty("spring.docker.compose.enabled", "false");

        SpringApplication.run(CmsApplication.class, args);
    }

    /*
      Seed initial test data on startup if in 'dev' profile.
     */
    /**
     * Seed initial test data on startup if in 'dev' profile.
     * Commented out to prevent automatic seeding on every startup.
     * Use DevSeederController to trigger manually.
     */
    
     @Bean
     
     @Profile("dev")
     public CommandLineRunner seedData(FullTestDataSeeder seeder) {
         CommandLineRunner commandLineRunner = args -> {
             System.out.println("--- Triggering Data Seeding ---");
             seeder.seedAllTestData();
             System.out.println("--- Data Seeding Complete ---");
         };
         return commandLineRunner;
    }
    
}
