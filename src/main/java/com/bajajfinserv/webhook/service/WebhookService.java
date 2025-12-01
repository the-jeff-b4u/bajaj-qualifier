package com.bajajfinserv.webhook.service;

import com.bajajfinserv.webhook.dto.SolutionRequest;
import com.bajajfinserv.webhook.dto.WebhookRequest;
import com.bajajfinserv.webhook.dto.WebhookResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService {
    
    private final RestTemplate restTemplate;
    
    @Value("${app.name}")
    private String name;
    
    @Value("${app.regNo}")
    private String regNo;
    
    @Value("${app.email}")
    private String email;
    
    private static final String GENERATE_WEBHOOK_URL = 
        "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
    
    public WebhookService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    public WebhookResponse generateWebhook() {
        WebhookRequest request = new WebhookRequest(name, regNo, email);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);
        
        ResponseEntity<WebhookResponse> response = restTemplate.exchange(
            GENERATE_WEBHOOK_URL,
            HttpMethod.POST,
            entity,
            WebhookResponse.class
        );
        
        return response.getBody();
    }
    
    public void submitSolution(String webhookUrl, String accessToken, String sqlQuery) {
        SolutionRequest request = new SolutionRequest(sqlQuery);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", accessToken);
        
        HttpEntity<SolutionRequest> entity = new HttpEntity<>(request, headers);
        
        ResponseEntity<String> response = restTemplate.exchange(
            webhookUrl,
            HttpMethod.POST,
            entity,
            String.class
        );
        
        System.out.println("Solution submitted successfully!");
        System.out.println("Response: " + response.getBody());
    }
    
    public boolean isOddRegNo() {
        String lastTwo = regNo.replaceAll("\\D", "");
        if (lastTwo.length() >= 2) {
            lastTwo = lastTwo.substring(lastTwo.length() - 2);
        }
        int number = Integer.parseInt(lastTwo);
        return number % 2 != 0;
    }
}