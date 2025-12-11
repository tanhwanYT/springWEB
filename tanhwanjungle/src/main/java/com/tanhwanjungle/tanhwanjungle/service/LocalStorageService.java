package com.tanhwanjungle.tanhwanjungle.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class LocalStorageService implements StorageService {

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    private final String webPathPrefix = "/uploads/";

    @PostConstruct
    public void init() throws IOException {
        Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(dir);
        System.out.println("LocalStorageService initialized. uploadDir=" + dir.toString());
    }

    @Override
    public String store(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) return null;

        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) ext = original.substring(original.lastIndexOf('.'));
        String filename = UUID.randomUUID().toString() + ext;

        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path target = uploadPath.resolve(filename);

        if (!target.startsWith(uploadPath)) {
            throw new IOException("Invalid file path");
        }

        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        return webPathPrefix + filename;
    }

    @Override
    public List<String> storeAll(MultipartFile[] files) throws IOException {
        List<String> urls = new ArrayList<>();
        if (files == null) return urls;
        for (MultipartFile f : files) {
            if (f != null && !f.isEmpty()) urls.add(store(f));
        }
        return urls;
    }

    @Override
    public void delete(String fileUrl) throws IOException {
        if (fileUrl == null || fileUrl.isEmpty()) return;
        String filename = Paths.get(fileUrl).getFileName().toString();
        Path file = Paths.get(uploadDir).resolve(filename).toAbsolutePath().normalize();
        Files.deleteIfExists(file);
    }
}
