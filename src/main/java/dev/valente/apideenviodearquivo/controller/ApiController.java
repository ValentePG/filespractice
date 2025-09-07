package dev.valente.apideenviodearquivo.controller;

import dev.valente.apideenviodearquivo.converter.Conversor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


@RestController
@RequestMapping("/api")
public class ApiController {

    private final Conversor conversor;

    public ApiController(Conversor conversor) {
        this.conversor = conversor;
    }

    @GetMapping("/upload/files/{filename}")
    public ResponseEntity<ClassPathResource> get(@PathVariable String filename, HttpServletRequest request)
            throws IOException {

        ClassPathResource classPathResource = new ClassPathResource("static/" + filename);
        byte[] bytesBeforeBase64 = Files.readAllBytes(classPathResource.getFile().toPath());
        String contentType = conversor.convertToBase64(bytesBeforeBase64);
        byte[] bytesAfterBase64 = conversor.convertToByte(contentType);
        String pasta = "uploads/images";
        Path directory = Files.createDirectories(Paths.get(pasta));
        Path file = directory.resolve(filename);
        Files.write(file, bytesAfterBase64);
        String content = "application/octet-stream";
        try {
            content = Files.probeContentType(classPathResource.getFile().toPath());
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
        if(filename.contains(".pdf")) {
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + classPathResource.getFilename() + "\"")
                    .body(classPathResource);
        } else if(filename.contains(".jpeg")) {
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + classPathResource.getFilename() + "\"")
                    .body(classPathResource);
        } else if(filename.contains(".png")) {
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + classPathResource.getFilename() + "\"")
                    .body(classPathResource);
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(content))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + classPathResource.getFilename() + "\"")
                .body(classPathResource);
    }
}
