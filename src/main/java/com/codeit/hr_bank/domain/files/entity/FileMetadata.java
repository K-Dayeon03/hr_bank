package com.codeit.hr_bank.domain.files.entity;

import com.codeit.hr_bank.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "files")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FileMetadata extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    //파일명
    @Column(nullable = false)
    private String originalName;

    //파일형식
    @Column(nullable = false)
    private String contentType;

    //크기
    @Column(nullable = false)
    private Long size;


    //실제 디스크에 저장한 이름
    @Column(nullable = false, unique = true)
    private String storedName;

    //저장 위치
    @Column(nullable = false)
    private String path;


    public FileMetadata(String originalName, String contentType, Long size, String storedName, String path) {
        this.originalName = originalName;
        this.contentType = contentType;
        this.size = size;
        this.storedName = storedName;
        this.path = path;
    }
}
