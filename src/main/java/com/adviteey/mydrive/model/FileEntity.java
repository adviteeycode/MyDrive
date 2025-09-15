package com.adviteey.mydrive.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "files")
public class FileEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String path;

    private String type;

    private Long size;

    private Long parentFolderId;

    private LocalDateTime createdAt;

    // public FileEntity(){}

    // public FileEntity(Long id,String name, String path, String type, Long size, Long parentFolderId, LocalDateTime createdAt){
    //     this.id = id;
    //     this.name = name;
    //     this.path = path;
    //     this.size = size;
    //     this.type = type;
    //     this.parentFolderId = parentFolderId;
    //     this.createdAt = createdAt;
    // }
}
