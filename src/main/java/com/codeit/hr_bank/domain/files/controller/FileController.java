package com.codeit.hr_bank.domain.files.controller;

import com.codeit.hr_bank.domain.files.entity.FileMetadata;
import com.codeit.hr_bank.domain.files.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;

    /*
     * 파일 다운로드
     * - id로 메타 정보를 찾고, 디스크의 실제 파일을 내려준다
     */
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        // 1. DB에서 메타 정보 찾기 (원래 이름, 형식, 위치)
        FileMetadata metadata = fileService.getMetadata(id);

        // 2. 메타 정보의 위치로 디스크에서 실제 파일 꺼내기
        Resource resource = fileService.loadAsResource(metadata);

        // 3. "원래 이름으로 다운로드해" 안내문 만들기 (한글 파일명이 깨지지 않게 UTF-8)
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(metadata.getOriginalName(), StandardCharsets.UTF_8)
                .build();

        // 4. 헤더 + 파일 내용을 담아 200으로 응답
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType(metadata.getContentType()))
                .contentLength(metadata.getSize())
                .body(resource);
    }
}