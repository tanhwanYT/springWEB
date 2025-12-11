package com.tanhwanjungle.tanhwanjungle.service;

import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

public interface StorageService {
    // 업로드하고 접근 가능한 (웹에서 사용 가능한) URL/경로 반환
    String store(MultipartFile file) throws IOException;

    // 여러 파일 업로드
    List<String> storeAll(MultipartFile[] files) throws IOException;

    // 삭제 (선택적)
    void delete(String fileUrl) throws IOException;
}