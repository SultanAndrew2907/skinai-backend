package com.smartcosmetic.skinai.controller;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class SkinController {

    @PostMapping("/analyze")
    public ResponseEntity<?> analyze(@RequestParam("file") MultipartFile file) {
        try {
            RestTemplate restTemplate = new RestTemplate();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            ByteArrayResource fileResource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            };
            HttpHeaders partHeaders = new HttpHeaders();
            partHeaders.setContentType(resolveImageType(file.getContentType(), file.getOriginalFilename()));
            HttpEntity<ByteArrayResource> filePart = new HttpEntity<>(fileResource, partHeaders);
            body.add("file", filePart);

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                    "http://localhost:5000/analyze",
                    requestEntity,
                    String.class
            );

            return ResponseEntity.status(response.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(response.getBody());

        } catch (RestClientResponseException e) {
            // Preserve Flask error status/body (4xx/5xx) so frontend sees the real message.
            String body = e.getResponseBodyAsString();
            return ResponseEntity.status(e.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body == null || body.isBlank() ? "{\"error\":\"Analyze failed\"}" : body);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Analyze failed", "message", e.getMessage()));
        }
    }

    private MediaType resolveImageType(String detectedType, String filename) {
        if (detectedType != null && !detectedType.isBlank()) {
            try {
                return MediaType.parseMediaType(detectedType);
            } catch (Exception ignored) {
                // fallback to extension checks below
            }
        }

        String safeName = Objects.toString(filename, "").toLowerCase();
        if (safeName.endsWith(".jpg") || safeName.endsWith(".jpeg")) {
            return MediaType.IMAGE_JPEG;
        }
        if (safeName.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        }
        if (safeName.endsWith(".webp")) {
            return MediaType.parseMediaType("image/webp");
        }
        return MediaType.APPLICATION_OCTET_STREAM;
    }
}
