package com.egemen.emailtaskconverter;

import com.egemen.emailtaskconverter.model.Task;
import com.egemen.emailtaskconverter.repository.TaskRepository;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
public class MailboxController {

    private final RestTemplate restTemplate = new RestTemplate();
    private final TaskExtractor taskExtractor;
    private final TaskRepository taskRepository;

    public MailboxController(TaskExtractor taskExtractor, TaskRepository taskRepository) {
        this.taskExtractor = taskExtractor;
        this.taskRepository = taskRepository;
    }

    // Visit http://localhost:8080/api/mailbox/mine?top=5
    // First visit redirects you to Google's real login page automatically.
    @GetMapping("/api/mailbox/mine")
    public List<Task> myRecentMessages(
            @RegisteredOAuth2AuthorizedClient("google") OAuth2AuthorizedClient authorizedClient,
            @RequestParam(defaultValue = "5") int top) {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(authorizedClient.getAccessToken().getTokenValue());
        HttpEntity<Void> request = new HttpEntity<>(headers);

        // Step 1: Gmail's list endpoint only returns message IDs, not content.
        String listUrl = UriComponentsBuilder
                .fromHttpUrl("https://gmail.googleapis.com/gmail/v1/users/me/messages")
                .queryParam("maxResults", top)
                .toUriString();

        Map<String, Object> listResponse = restTemplate
                .exchange(listUrl, HttpMethod.GET, request, Map.class)
                .getBody();

        List<Map<String, Object>> messageRefs =
                (List<Map<String, Object>>) listResponse.getOrDefault("messages", List.of());

        // Step 2: fetch each message's subject/from/snippet individually —
        // Gmail's API is ID-first, unlike Graph which returns full messages
        // in one call. We only ask for the metadata we need (not the full body).
        List<Task> results = new ArrayList<>();
        for (Map<String, Object> ref : messageRefs) {
            String messageId = (String) ref.get("id");

            String detailUrl = UriComponentsBuilder
                    .fromHttpUrl("https://gmail.googleapis.com/gmail/v1/users/me/messages/" + messageId)
                    .queryParam("format", "metadata")
                    .queryParam("metadataHeaders", "Subject")
                    .queryParam("metadataHeaders", "From")
                    .toUriString();

            Map<String, Object> detail = restTemplate
                    .exchange(detailUrl, HttpMethod.GET, request, Map.class)
                    .getBody();

            Task task = taskExtractor.extract(detail);
            taskRepository.save(task);
            results.add(task);
        }

        return results;
    }
}
