package com.demo.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class PythonFaceService {

    String pythonServiceUrl = "http://localhost:8000";

    @Autowired
    RestTemplate restTemplate;

    public void registerFaceFromUrl(String username, String imageUrl) {
        String registerUrl = pythonServiceUrl + "/api/register-face";
        System.out.println("Notifying Python service at: " + registerUrl + " for user: " + username);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // MODIFIED: The payload now contains 'name' and 'imageUrl'
            Map<String, String> requestPayload = Map.of(
                    "name", username,
                    "imageUrl", imageUrl
            );

            HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestPayload, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(registerUrl, requestEntity, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("Successfully notified Python to register face from URL. Response: " + response.getBody());
            } else {
                System.err.println("Failed to register face with Python service. Status: " +
                        response.getStatusCode() + " Body: " + response.getBody());
            }
        } catch (Exception e) {
            System.err.println("Could not connect to Python face recognition service. Error: " + e.getMessage());
        }
    }
}
