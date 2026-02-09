package com.zapastyle.controller;

import org.springframework.core.io.Resource;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
@SuppressWarnings("null")
public class ImageController {

    // Serve images from project src/ folder as a fallback if not present in classpath static
    @GetMapping("/img/{filename:.+}")
    public ResponseEntity<Resource> image(@PathVariable String filename) {
        // Try classpath static first (Spring will serve it automatically), but we also handle filesystem fallback.
        // Filesystem path: <project root>/src/<filename>
        try {
            String userDir = System.getProperty("user.dir");

            // 1) Try project static folder: src/main/resources/static/img/<filename>
            Path staticFile = Paths.get(userDir, "src", "main", "resources", "static", "img", filename).toAbsolutePath().normalize();
            if (Files.exists(staticFile) && !Files.isDirectory(staticFile)) {
                PathResource resource = new PathResource(staticFile);
                String contentType = Files.probeContentType(staticFile);
                if (contentType == null) contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
                return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, contentType).body(resource);
            }

            // 2) Try classpath resource: static/img/<filename>
            ClassPathResource cp = new ClassPathResource("static/img/" + filename);
            if (cp.exists() && cp.isReadable()) {
                String contentType = java.net.URLConnection.getFileNameMap().getContentTypeFor(filename);
                if (contentType == null) contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
                return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, contentType).body(cp);
            }

            // 3) Fallback: project root src/<filename> (original location)
            Path file = Paths.get(userDir, "src", filename).toAbsolutePath().normalize();
            if (!Files.exists(file) || Files.isDirectory(file)) {
                return ResponseEntity.notFound().build();
            }

            PathResource resource = new PathResource(file);
            String contentType = Files.probeContentType(file);
            if (contentType == null) {
                contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, contentType)
                    .body(resource);
        } catch (IOException ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
