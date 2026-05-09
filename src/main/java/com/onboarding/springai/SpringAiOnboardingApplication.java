package com.onboarding.springai;

import com.onboarding.springai.config.WorkflowProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(WorkflowProperties.class)
public class SpringAiOnboardingApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiOnboardingApplication.class, args);
    }
}
