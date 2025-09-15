package com.adviteey.mydrive.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.adviteey.mydrive.model.FileEntity;
import com.adviteey.mydrive.service.FileStorageService;

@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = "http://localhost:3000")
public class FileController {

    private final FileStorageService fileStorageService;

    public FileController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file,
            @RequestParam(value = "parentFolderId", required = false) Long parentFolderId) {
        try {
            String response = fileStorageService.saveFile(file, parentFolderId);
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("File upload failed!");
        }
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long id) {
        try {
            // get MySQL metadata
            FileEntity fileEntity = fileStorageService.getFileById(id);
            // get file path using meta
            Path path = Paths.get(fileEntity.getPath());

            Resource resource = new UrlResource(path.toUri());

            return ResponseEntity.ok()
                    .header("content-Disposition", "attachment; filename=\"" + fileEntity.getName() + "\"")
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.status(404).build();
        }
    }

    @GetMapping("/list")
    public ResponseEntity<List<FileEntity>> getList(@RequestParam(value = "parentFolderId",required = false) Long parentFolderIdLong) {
        List<FileEntity> files;
        if(parentFolderIdLong == null){
            files = fileStorageService.getFilesInFolder(null);
        }else{
            files = fileStorageService.getFilesInFolder(parentFolderIdLong);
        }

        return ResponseEntity.ok(files);
    }


    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteFile(@PathVariable Long id){
        try{
            // get metadata from MySQL
            FileEntity fileEntity = fileStorageService.getFileById(id);
            // get path using metadata
            Path path = Paths.get(fileEntity.getPath());
            // delete file from the disk
            Files.deleteIfExists(path);
            // deletion inside MySQL
            fileStorageService.deleteById(id);
            return ResponseEntity.ok().body("File deleted Successfully.");
        }catch(Exception e){
            return ResponseEntity.status(500).body("Failed to delete file..");
        }
    }
}
