package com.idrop.dto;

public record FileUploadResponse(String fileName, String fileType, long sizeBytes, String storagePath) { }
