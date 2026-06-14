package com.shreya.tasks.file.dto;

import lombok.*;

public class FileDtos {

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class UploadResponse {
        private String fileId;
        private String originalName;
        private String contentType;
        private long sizeBytes;
        private String downloadUrl;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class FileInfo {
        private String fileId;
        private String originalName;
        private String contentType;
        private long sizeBytes;
        private String taskId;
        private String uploadedBy;
        private String uploadedAt;
    }
}
