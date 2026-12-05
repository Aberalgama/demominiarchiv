package com.miniarchiv.dto;

import com.miniarchiv.model.Category;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record DocumentResponse(
    Long id,
    String title,
    String description,
    Category category,
    List<String> tags,
    LocalDate expiryDate,
    String fileName,
    Long fileSize,
    String fileContentType,
    boolean hasFile,
    LocalDateTime createdAt
) {}