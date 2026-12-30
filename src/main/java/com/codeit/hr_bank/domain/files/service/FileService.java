package com.codeit.hr_bank.domain.files.service;

import com.codeit.hr_bank.domain.files.entity.FileMetadata;
import com.codeit.hr_bank.domain.files.repository.FileMetadataRepository;
import com.codeit.hr_bank.global.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileService {

    private final FileMetadataRepository fileMetadataRepository;

    // application.yaml의 hrbank.storage.local.root-path 값("./uploads")
    @Value("${hrbank.storage.local.root-path}")
    private String rootPath;

    /*
     * 파일 저장
     * - 실제 파일은 로컬 디스크(uploads 폴더)에 저장
     * - 메타 정보(이름, 형식, 크기, 위치)는 DB에 저장
     * @param file 사용자가 업로드한 파일
     * @return 저장된 파일 메타 정보(id 포함)
     */
    @Transactional
    public FileMetadata save(MultipartFile file) {
        // 1. 원래 이름 꺼내기 (예: "profile.png")
        String originalName = file.getOriginalFilename();

        // 2. 겹치지 않는 저장 이름 만들기 (UUID)
        String storedName = UUID.randomUUID() + "_" + originalName;

        try {
            // 3. 저장 폴더 주소를 만들고, 폴더가 없으면 생성
            Path directory = Paths.get(rootPath).toAbsolutePath();
            Files.createDirectories(directory);

            // 4. 폴더 주소 + 저장 이름 = 최종 파일 주소 → 디스크에 복사
            Path target = directory.resolve(storedName);
            Files.copy(file.getInputStream(), target);

            // 5. 메타 정보를 DB에 저장
            FileMetadata metadata = new FileMetadata(
                    originalName,
                    file.getContentType(),  // 예: "image/png"
                    file.getSize(),         // 바이트 단위 크기
                    storedName,
                    target.toString()       // 실제 저장 위치
            );
            return fileMetadataRepository.save(metadata);

        } catch (IOException e) {
            // 디스크 저장 중 문제(권한 없음, 용량 부족 등)가 생기면
            throw new RuntimeException("파일 저장에 실패했습니다.", e);
        }
    }

    /*
    파일 메타 정보 조회
    -없는 아이디면 예외
     */
    @Transactional(readOnly = true)
    public FileMetadata getMetadata(Long id) {
        return fileMetadataRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("존재하지 않는 파일입니다. ID =" + id));

    }
    /*
     * 실제 파일 내용 꺼내기
     * - 메타 정보의 path로 디스크에서 파일을 찾음
     */
    public Resource loadAsResource(FileMetadata metadata) {
        Path path = Paths.get(metadata.getPath());
        // 디스크에 파일이 실제로 없으면 예외 (DB엔 있는데 누가 폴더에서 지운 경우)
        if (!Files.exists(path)) {
            throw new NotFoundException("디스크에 파일이 존재하지 않습니다.");
        }
        return new FileSystemResource(path);
    }

    /*
     * 파일 삭제
     * - 디스크의 실제 파일과 DB의 메타 정보를 둘 다 지운다
     */
    @Transactional
    public void delete(Long id) {
        // 1. 메타 정보 찾기 (없으면 예외) - 이미 만든 메서드 재사용!
        FileMetadata metadata = getMetadata(id);

        try {
            // 2. 디스크에서 실제 파일 삭제 (이미 없으면 그냥 넘어감)
            Files.deleteIfExists(Paths.get(metadata.getPath()));
        } catch (IOException e) {
            throw new RuntimeException("파일 삭제에 실패했습니다.", e);
        }

        // 3. DB에서 메타 정보 삭제
        fileMetadataRepository.delete(metadata);
    }
}
