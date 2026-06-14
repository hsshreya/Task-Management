package com.shreya.tasks.gateway.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import java.io.IOException;
import java.util.*;

@RestController
@RequiredArgsConstructor
@Slf4j
public class ProxyController {

    private final RestTemplate restTemplate;

    @Value("${services.auth}")  private String authUrl;
    @Value("${services.task}")  private String taskUrl;
    @Value("${services.file}")  private String fileUrl;

    // ── Auth routes (public) ──────────────────────────────

    @PostMapping("/api/auth/register")
    public ResponseEntity<?> register(HttpServletRequest req) throws IOException {
        return proxy(req, authUrl);
    }

    @PostMapping("/api/auth/login")
    public ResponseEntity<?> login(HttpServletRequest req) throws IOException {
        return proxy(req, authUrl);
    }

    @GetMapping("/api/auth/validate")
    public ResponseEntity<?> validateToken(HttpServletRequest req) throws IOException {
        return proxy(req, authUrl);
    }

    // ── Task routes (JWT-protected) ───────────────────────

    @RequestMapping(value = "/api/tasks/**", method = {
            RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE
    })
    public ResponseEntity<?> tasks(HttpServletRequest req) throws IOException {
        return proxy(req, taskUrl);
    }

    // ── File routes (JWT-protected) ───────────────────────

    @PostMapping("/api/files/upload")
    public ResponseEntity<?> uploadFile(
            @RequestParam("file")   MultipartFile file,
            @RequestParam("taskId") String taskId,
            HttpServletRequest req) {
        try {
            String url = fileUrl + "/api/files/upload";

            org.springframework.util.LinkedMultiValueMap<String, Object> body =
                    new org.springframework.util.LinkedMultiValueMap<>();
            body.add("file", new org.springframework.core.io.ByteArrayResource(file.getBytes()) {
                @Override public String getFilename() { return file.getOriginalFilename(); }
            });
            body.add("taskId", taskId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            copyUserHeaders(req, headers);

            return restTemplate.postForEntity(url, new HttpEntity<>(body, headers), Object.class);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (Exception e) {
            log.error("File upload proxy failed: {}", e.getMessage());
            return ResponseEntity.status(500).body(Map.of("error", "Upload failed"));
        }
    }

    @GetMapping("/api/files/{fileId}/download")
    public ResponseEntity<?> downloadFile(@PathVariable String fileId, HttpServletRequest req) throws IOException {
        return proxy(req, fileUrl);
    }

    @DeleteMapping("/api/files/{fileId}")
    public ResponseEntity<?> deleteFile(@PathVariable String fileId, HttpServletRequest req) throws IOException {
        return proxy(req, fileUrl);
    }

    // ── Health ────────────────────────────────────────────

    @GetMapping("/api/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "api-gateway"));
    }

    // ── Generic proxy ─────────────────────────────────────

    private ResponseEntity<?> proxy(HttpServletRequest req, String baseUrl) throws IOException {
        String path  = req.getRequestURI();
        String query = req.getQueryString();
        String url   = baseUrl + path + (query != null ? "?" + query : "");

        HttpHeaders headers = new HttpHeaders();
        copyUserHeaders(req, headers);

        String contentType = req.getContentType();
        if (contentType != null) headers.set(HttpHeaders.CONTENT_TYPE, contentType);

        byte[] body = (req.getContentLength() > 0 || "POST".equals(req.getMethod()) || "PUT".equals(req.getMethod()))
                ? StreamUtils.copyToByteArray(req.getInputStream())
                : null;

        HttpEntity<byte[]> entity = new HttpEntity<>(body, headers);
        HttpMethod method = HttpMethod.valueOf(req.getMethod());

        try {
            return restTemplate.exchange(url, method, entity, byte[].class);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .headers(e.getResponseHeaders())
                    .body(e.getResponseBodyAsString());
        } catch (Exception e) {
            log.error("Proxy error {} {}: {}", method, url, e.getMessage());
            return ResponseEntity.status(502).body(Map.of("error", "Gateway error"));
        }
    }

    private void copyUserHeaders(HttpServletRequest req, HttpHeaders headers) {
        for (String h : List.of("X-User-Id","X-User-Email","X-User-Name","X-User-Role","Authorization")) {
            String val = req.getHeader(h);
            if (val != null) headers.set(h, val);
        }
    }
}
