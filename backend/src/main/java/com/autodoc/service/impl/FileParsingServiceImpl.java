package com.autodoc.service.impl;

import com.autodoc.exception.FileSizeExceededException;
import com.autodoc.exception.UnsupportedFileTypeException;
import com.autodoc.service.FileParsingService;
import com.autodoc.util.ZipFileUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.Arrays;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileParsingServiceImpl implements FileParsingService {

    private static final long MAX_FILE_SIZE = 50 * 1024 * 1024; // 50 MB
    private static final String[] SUPPORTED_MIME_TYPES = {"application/zip", "application/x-zip-compressed"};
    private static final String[] SUPPORTED_EXTENSIONS = {"zip"};

    private final ZipFileUtil zipFileUtil;

    @Override
    public int countFiles(byte[] archiveBytes) {
        if (archiveBytes == null || archiveBytes.length == 0) {
            return 0;
        }
        return zipFileUtil.countFiles(archiveBytes);
    }

    public void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new UnsupportedFileTypeException("File is empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new FileSizeExceededException(
                String.format("File size exceeds maximum limit of %d MB", MAX_FILE_SIZE / 1024 / 1024)
            );
        }

        String contentType = file.getContentType();
        boolean isSupportedMime = contentType != null && 
            Arrays.asList(SUPPORTED_MIME_TYPES).contains(contentType.toLowerCase());
        
        String filename = file.getOriginalFilename();
        boolean isSupportedExtension = filename != null && 
            Arrays.stream(SUPPORTED_EXTENSIONS)
                .anyMatch(ext -> filename.toLowerCase().endsWith("." + ext));

        if (!isSupportedMime && !isSupportedExtension) {
            throw new UnsupportedFileTypeException(
                "Only .zip files are supported. Received: " + filename
            );
        }
    }
}
