package com.adviteey.mydrive.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.adviteey.mydrive.model.FileEntity;
import com.adviteey.mydrive.repository.FileRepository;

@Service
public class FileStorageService {

    // this is the location mentioned inside the application.properties to hold the files
    @Value("${file.upload-dir}")
    private String uploadDir;

    // no need to declare it as @AutoWired because it has only one parameter 
    // so, --> handle with constructor
    private final FileRepository fileRepository;

    // constructor
    public FileStorageService(FileRepository fileRepository){
        this.fileRepository = fileRepository;
    }


    // save the file coming from the UI to "file.upload.dir" mentioned inside the application.properties
    public String saveFile(MultipartFile file, Long parentFolderId) throws IOException{
        // get the path where we are uploading the files --> file.upload.dir(uploadDir)
        Path uploadPath = Paths.get(uploadDir);

        if(!Files.exists(uploadPath)){ // if path does not exist -> first time
            Files.createDirectories(uploadPath); // create directory -> uploads/ 
        }

        ///////////////////////////////////////////////////////////////////////////////
        /// PUT FILE INTO STORAGE ----------------------------------------------------- 
        // get the filename which is coming from the MultipartFile
        String fileName = file.getOriginalFilename(); // -> sample.txt
        Path filePath = uploadPath.resolve(fileName); // -> /uploads/sample.txt
        // copy the file on the above filepath
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        ///////////////////////////////////////////////////////////////////////////////
        /// PUT ITS RESPECTIVE PATH INTO MySQL DATABASE (metadata)
        FileEntity fileEntity = new FileEntity();
        fileEntity.setName(fileName);
        fileEntity.setPath(filePath.toString());  // Path as string 
        fileEntity.setSize(file.getSize());
        fileEntity.setType("file");
        fileEntity.setParentFolderId(parentFolderId);
        fileEntity.setCreatedAt(LocalDateTime.now());

        fileRepository.save(fileEntity); // save at file table using JpaRepository

        return "File uploaded Successfully.";
    }


    // get all files available inside the folder
    public List<FileEntity> getFilesInFolder(Long parentFolderId){
        if(parentFolderId == null){
            return fileRepository.findAll()
                .stream()
                .filter(f->f.getParentFolderId()==null)
                .collect(Collectors.toList());
        }else{
            return fileRepository.findAll()
                .stream()
                .filter(f->parentFolderId.equals(f.getParentFolderId()))
                .collect(Collectors.toList());
        }
    }

    // get file by id
    public FileEntity getFileById(Long id){
        return fileRepository.findById(id).orElseThrow(()-> new RuntimeException("File not found"));
    }

    // delete file by id
    public void deleteById(Long id){
        fileRepository.deleteById(id);
    }
    

}
