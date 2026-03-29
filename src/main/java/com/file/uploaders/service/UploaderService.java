package com.file.uploaders.service;

import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

@Service
public interface UploaderService {
    public String uploaderData(InputStream byteArrayInputStream) throws IOException;
    public ByteArrayInputStream getAllUserRecord(String type) throws IOException;
}
