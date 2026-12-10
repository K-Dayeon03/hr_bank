package com.codeit.hr_bank.domain.files.repository;

import com.codeit.hr_bank.domain.files.entity.FileMetadata;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FileMetadataRepository extends JpaRepository<FileMetadata,Long> {
    FileMetadata findByid(Long id);
}
