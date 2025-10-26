package com.example.cakeshop.service;

import java.io.IOException;
import org.springframework.web.multipart.MultipartFile;

public interface StorageService {
    String storeCakeImage(MultipartFile file) throws IOException;
    String storeCustomDesign(MultipartFile file) throws IOException;
}
