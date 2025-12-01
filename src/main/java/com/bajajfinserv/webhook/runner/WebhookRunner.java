package com.bajajfinserv.webhook.runner;

import com.bajajfinserv.webhook.dto.WebhookResponse;
import com.bajajfinserv.webhook.service.SqlSolutionService;
import com.bajajfinserv.webhook.service.WebhookService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class WebhookRunner implements CommandLineRunner {
    
    private final WebhookService webhookService;
    private final SqlSolutionService sqlSolutionService;
    
    public WebhookRunner(WebhookService webhookService, 
                         SqlSolutionService sqlSolutionService) {
        this.webhookService = webhookService;
        this.sqlSolutionService = sqlSolutionService;
    }
    
    @Override
    public void run(String... args) throws Exception {
        System.out.println("==============================================");
        System.out.println("Starting Webhook Qualifier Application...");
        System.out.println("Registration: 22BCT0353 (Question 1 - ODD)");
        System.out.println("==============================================");
        
        // Step 1: Generate webhook
        System.out.println("\n[STEP 1] Generating webhook...");
        WebhookResponse webhookResponse = webhookService.generateWebhook();
        
        System.out.println("✓ Webhook URL: " + webhookResponse.getWebhook());
        System.out.println("✓ Access Token received");
        
        // Step 2: Determine which question based on regNo
        boolean isOdd = webhookService.isOddRegNo();
        System.out.println("\n[STEP 2] Question type: " + (isOdd ? "Odd (Question 1)" : "Even (Question 2)"));
        
        // Step 3: Get SQL solution
        System.out.println("\n[STEP 3] Preparing SQL solution...");
        String sqlQuery = sqlSolutionService.getSolutionQuery(isOdd);
        System.out.println("✓ SQL Query prepared");
        
        // Step 4: Submit solution
        System.out.println("\n[STEP 4] Submitting solution to webhook...");
        webhookService.submitSolution(
            webhookResponse.getWebhook(),
            webhookResponse.getAccessToken(),
            sqlQuery
        );
        
        System.out.println("\n==============================================");
        System.out.println("✓ Process completed successfully!");
        System.out.println("==============================================");
    }
}