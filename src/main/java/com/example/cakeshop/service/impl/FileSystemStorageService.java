package com.example.cakeshop.service.impl;

import com.example.cakeshop.service.StorageService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileSystemStorageService implements StorageService {

    private final Path rootLocation;

    public FileSystemStorageService(@Value("${app.storage.root:uploads}") String root) {
        this.rootLocation = Paths.get(root).toAbsolutePath().normalize();
        try {
            Files.createDirectories(rootLocation.resolve("cakes"));
            Files.createDirectories(rootLocation.resolve("designs"));
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage", e);
        }
    }

    @Override
    public String storeCakeImage(MultipartFile file) throws IOException {
        return store(file, "cakes");
    }

    @Override
    public String storeCustomDesign(MultipartFile file) throws IOException {
        return store(file, "designs");
    }

    private String store(MultipartFile file, String folder) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String filename = StringUtils.cleanPath(file.getOriginalFilename());
        String extension = "";
        int dot = filename.lastIndexOf('.');
        if (dot >= 0) {
            extension = filename.substring(dot);
        }
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String relativeName = folder + "/" + timestamp + "-" + UUID.randomUUID() + extension;
        Path target = rootLocation.resolve(relativeName);
        Files.createDirectories(target.getParent());
        Files.copy(file.getInputStream(), target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        return ("uploads/" + relativeName).replace('\\', '/');
    }
}
