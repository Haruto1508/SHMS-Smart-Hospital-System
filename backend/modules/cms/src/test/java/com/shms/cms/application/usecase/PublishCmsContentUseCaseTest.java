package com.shms.cms.application.usecase;

import com.shms.cms.domain.model.CmsContent;
import com.shms.cms.infrastructure.persistence.CmsContentRepository;
import com.shms.common.exception.ConflictException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PublishCmsContentUseCaseTest {

    @Mock
    private CmsContentRepository contentRepository;

    @InjectMocks
    private PublishCmsContentUseCase useCase;

    @Test
    void execute_shouldRejectAlreadyPublishedContent() {
        UUID id = UUID.randomUUID();
        when(contentRepository.findById(id)).thenReturn(Optional.of(CmsContent.builder().id(id).published(true).build()));
        assertThrows(ConflictException.class, () -> useCase.execute(id));
    }
}
