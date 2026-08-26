package com.egemen.emailtaskconverter;

import com.egemen.emailtaskconverter.model.Task;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

@Component
public class TaskExtractor {

    public Task extract(Map<String, Object> gmailMessage) {
        String id = (String) gmailMessage.get("id");
        String preview = (String) gmailMessage.get("snippet");

        Map<String, Object> payload = (Map<String, Object>) gmailMessage.get("payload");
        List<Map<String, Object>> headers = (List<Map<String, Object>>) payload.get("headers");

        String subject = findHeader(headers, "Subject");
        String sender = findHeader(headers, "From");

        List<String> labelIds = (List<String>) gmailMessage.getOrDefault("labelIds", List.of());
        String category = findCategory(labelIds);
        boolean read = !labelIds.contains("UNREAD");

        long epochMillis = Long.parseLong((String) gmailMessage.get("internalDate"));
        LocalDateTime receivedAt = Instant.ofEpochMilli(epochMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        return new Task(id, subject, sender, preview, receivedAt, category, read);
    }

    private String findHeader(List<Map<String, Object>> headers, String name) {
        for (Map<String, Object> header : headers) {
            if (name.equals(header.get("name"))) {
                return (String) header.get("value");
            }
        }
        return null;
    }

    private String findCategory(List<String> labelIds) {
        for (String label : labelIds) {
            if (label.startsWith("CATEGORY_")) {
                return label.substring("CATEGORY_".length());
            }
        }
        return "UNCATEGORIZED";
    }
}
