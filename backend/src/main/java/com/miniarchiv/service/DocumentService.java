package com.miniarchiv.service;

import com.miniarchiv.dto.DocumentRequest;
import com.miniarchiv.dto.DocumentResponse;
import com.miniarchiv.model.Category;
import com.miniarchiv.model.Document;
import com.miniarchiv.repository.DocumentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

import static org.springframework.http.HttpStatus.*;

@Service
public class DocumentService {

    private final DocumentRepository repo;
    private final Path uploadDir;

    private static final long MAX_SIZE = 10 * 1024 * 1024;
    private static final Set<String> ALLOWED_EXT = Set.of("pdf", "png", "jpg", "jpeg", "docx", "xlsx");
    private static final Set<String> ALLOWED_TYPES = Set.of(
        "application/pdf", "image/png", "image/jpeg",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    );

    public DocumentService(DocumentRepository repo, @Value("${app.upload-dir:/tmp/miniarchiv-uploads}") String uploadDir) throws IOException {
        this.repo = repo;
        this.uploadDir = Paths.get(uploadDir);
        Files.createDirectories(this.uploadDir);
    }

    public Page<DocumentResponse> search(String search, Category category, String tag, int page, int size, String sort) {
        Sort sortObj = parseSort(sort);
        Pageable pageable = PageRequest.of(page, size, sortObj);
        return repo.search(search, category, tag, pageable).map(this::toResponse);
    }

    public DocumentResponse get(Long id) {
        return toResponse(findOrThrow(id));
    }

    public DocumentResponse create(DocumentRequest req, MultipartFile file) {
        Document doc = new Document();
        apply(req, doc);
        if (file != null && !file.isEmpty()) {
            storeFile(doc, file);
        }
        return toResponse(repo.save(doc));
    }

    public DocumentResponse update(Long id, DocumentRequest req) {
        Document doc = findOrThrow(id);
        apply(req, doc);
        return toResponse(repo.save(doc));
    }

    public void delete(Long id) {
        Document doc = findOrThrow(id);
        deleteFileIfExists(doc);
        repo.delete(doc);
    }

    public ResponseEntity<Resource> download(Long id) {
        Document doc = findOrThrow(id);
        if (doc.getStoredFileName() == null) {
            throw new ResponseStatusException(NOT_FOUND, "Keine Datei für dieses Dokument");
        }
        try {
            Path path = uploadDir.resolve(doc.getStoredFileName()).normalize();
            Resource res = new UrlResource(path.toUri());
            if (!res.exists()) throw new ResponseStatusException(NOT_FOUND, "Datei nicht gefunden");
            return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(doc.getFileContentType() != null ? doc.getFileContentType() : "application/octet-stream"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + doc.getFileName() + "\"")
                .body(res);
        } catch (IOException e) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "Download fehlgeschlagen");
        }
    }

    // --- Helper ---

    private void apply(DocumentRequest req, Document doc) {
        doc.setTitle(req.title());
        doc.setDescription(req.description());
        doc.setCategory(req.category());
        doc.setTags(req.tags() != null ? new ArrayList<>(req.tags()) : new ArrayList<>());
        doc.setExpiryDate(req.expiryDate());
    }

    private void storeFile(Document doc, MultipartFile file) {
        if (file.getSize() > MAX_SIZE) {
            throw new ResponseStatusException(BAD_REQUEST, "Datei zu groß, max. 10 MB erlaubt");
        }
        String original = file.getOriginalFilename() != null ? file.getOriginalFilename() : "datei";
        String ext = getExt(original).toLowerCase();
        if (!ALLOWED_EXT.contains(ext) || (file.getContentType() != null && !ALLOWED_TYPES.contains(file.getContentType()) && !file.getContentType().startsWith("image/"))) {
            // Wir prüfen primär Extension, Content-Type ist oft unzuverlässig
            if (!ALLOWED_EXT.contains(ext)) {
                throw new ResponseStatusException(BAD_REQUEST, "Dateityp nicht erlaubt. Erlaubt: PDF, PNG, JPG, DOCX, XLSX");
            }
        }
        String stored = UUID.randomUUID() + "." + ext;
        try {
            Files.copy(file.getInputStream(), uploadDir.resolve(stored), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "Datei konnte nicht gespeichert werden");
        }
        doc.setFileName(original);
        doc.setStoredFileName(stored);
        doc.setFileSize(file.getSize());
        doc.setFileContentType(file.getContentType());
    }

    private void deleteFileIfExists(Document doc) {
        if (doc.getStoredFileName() != null) {
            try { Files.deleteIfExists(uploadDir.resolve(doc.getStoredFileName())); } catch (IOException ignored) {}
        }
    }

    private Document findOrThrow(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Dokument nicht gefunden"));
    }

    private DocumentResponse toResponse(Document d) {
        return new DocumentResponse(d.getId(), d.getTitle(), d.getDescription(), d.getCategory(),
            d.getTags(), d.getExpiryDate(), d.getFileName(), d.getFileSize(), d.getFileContentType(),
            d.getStoredFileName() != null, d.getCreatedAt());
    }

    private Sort parseSort(String sort) {
        // Erwartet: "createdAt,desc" oder "title,asc"
        try {
            String[] parts = sort.split(",");
            Sort.Direction dir = parts.length > 1 && parts[1].equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
            String field = parts[0].equals("title") ? "title" : "createdAt";
            return Sort.by(dir, field);
        } catch (Exception e) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }
    }

    private String getExt(String name) {
        int i = name.lastIndexOf('.');
        return i >= 0 ? name.substring(i + 1) : "";
    }
}