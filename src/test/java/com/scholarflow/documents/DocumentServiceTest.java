package com.scholarflow.documents;

import org.springframework.web.multipart.MultipartFile;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DocumentServiceTest {
    final DocumentRepository repo=mock(DocumentRepository.class);
    final DocumentService service=new DocumentService(repo);

    @Test void refusesUnauthorizedDelete() {
        when(repo.lock(1L,"a")).thenReturn(false);
        assertFalse(service.delete(1L,8L,"a"));
        verify(repo,never()).remove(anyLong(),anyLong());
    }
    @Test void rejectsOversizedFile() throws Exception {
        MultipartFile file=mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("test.pdf");
        when(file.getContentType()).thenReturn("application/pdf");
        when(file.getSize()).thenReturn(1048577L);
        assertFalse(service.upload(1L,"a",file));
        verifyNoInteractions(repo);
    }
    @Test void rejectsFakeHeader() throws Exception {
        MultipartFile file=mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("test.pdf");
        when(file.getContentType()).thenReturn("application/pdf");
        when(file.getSize()).thenReturn(20L);
        when(file.getBytes()).thenReturn(new byte[20]);
        when(repo.lock(1L,"a")).thenReturn(true);
        assertFalse(service.upload(1L,"a",file));
        verify(repo,never()).store(anyLong(),anyString(),any());
    }
}
