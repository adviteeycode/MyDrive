package com.adviteey.mydrive.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.adviteey.mydrive.model.FileEntity;


public interface FileRepository extends JpaRepository<FileEntity,Long>{
        
}
