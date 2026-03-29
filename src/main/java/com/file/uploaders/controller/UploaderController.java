package com.file.uploaders.controller;


import com.file.uploaders.exception.CustomException;
import com.file.uploaders.service.UploaderService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;

@RestController
@RequestMapping("/api/v1/upload")
public class UploaderController {

    private final UploaderService service;

    private UploaderController(UploaderService uploaderService) {
        this.service = uploaderService;
    }

    @PostMapping("/file")
    public ResponseEntity<String> fileUploader(@RequestParam("file") MultipartFile multipartFile) throws IOException {
        if (!multipartFile.getContentType().equals("application/xlsx"))
            throw new CustomException("File type not accepted !");
        service.uploaderData(multipartFile.getInputStream());
        return ResponseEntity.ok().body("fileUploaded successfully");
    }

    @GetMapping("/file/{type}")
    public ResponseEntity<InputStreamResource> downloader(@PathVariable("type") final String type) throws IOException {
        ByteArrayInputStream file = service.getAllUserRecord(type);
        String fileTypeHeader = "attachment; filename=users." + type;
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add("content-Disposition", fileTypeHeader);
        return ResponseEntity.ok()
                .headers(httpHeaders)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new InputStreamResource(file));
    }
}
