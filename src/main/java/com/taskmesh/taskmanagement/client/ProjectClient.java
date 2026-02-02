package com.taskmesh.taskmanagement.client;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class ProjectClient {

    private final RestTemplate restTemplate;


    public ProjectClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void verifyManager(Long projectId, String token) {

        HttpHeaders headers = new HttpHeaders();

        // IMPORTANT: ensure Bearer prefix
        if (!token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        headers.set(HttpHeaders.AUTHORIZATION, token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        restTemplate.exchange(
                "http://localhost:8081/projects/" + projectId + "/verify-manager",
                HttpMethod.GET,
                entity,
                Void.class
        );
    }

    public void verifyMember(Long projectId, Long userId, String token) {

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        restTemplate.exchange(
                "http://localhost:8081/projects/" + projectId + "/members/" + userId,
                HttpMethod.GET,
                entity,
                Void.class
        );
    }

}
