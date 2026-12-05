package com.miniarchiv.dto;

import com.miniarchiv.model.Category;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

public record DocumentRequest(
    @NotBlank(message = "Titel ist Pflicht")
    @Size(min = 3, max = 100, message = "Titel muss 3-100 Zeichen lang sein")
    String title,

    @Size(max = 2000, message = "Beschreibung darf max. 2000 Zeichen lang sein")
    String description,

    @NotNull(message = "Kategorie ist Pflicht")
    Category category,

    List<@Size(min = 1, max = 10, message = "Tag muss zwischen 1-10 Zeichen lang sein") String> tags,

    @Future(message = "Ablaufdatum muss in der Zukunft liegen")
    LocalDate expiryDate
) {}