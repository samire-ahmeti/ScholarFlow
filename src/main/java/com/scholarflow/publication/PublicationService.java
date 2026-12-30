package com.scholarflow.publication;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PublicationService {
    private final PublicationRepository repository;
    public PublicationService(PublicationRepository repository) { this.repository=repository; }
    @Transactional
    public boolean publish(long id) {
        return id>0 && repository.publish(id);
    }
}
