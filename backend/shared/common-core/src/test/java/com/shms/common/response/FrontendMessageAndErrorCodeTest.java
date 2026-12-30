package com.shms.common.response;

import com.shms.common.exception.BaseBusinessException;
import com.shms.common.exception.CommonErrorCode;
import com.shms.common.exception.GlobalExceptionHandler;
import com.shms.common.i18n.MessageResolver;
import com.shms.common.i18n.ResponseMessageCode;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.http.HttpStatus;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class FrontendMessageAndErrorCodeTest {

    private final MessageResolver messageResolver = createResolver();
    private final FrontendMessageResponse frontendResponse = new FrontendMessageResponse(messageResolver);
    private final GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler(messageResolver);

    private static MessageResolver createResolver() {
        ResourceBundleMessageSource source = new ResourceBundleMessageSource();
        source.setBasename("messages");
        source.setDefaultEncoding(StandardCharsets.UTF_8.name());
        return new MessageResolver(source);
    }

    @Test
    void frontendMessageResponse_shouldReturnCodeAndLocalizedMessage() {
        var entity = frontendResponse.created(ResponseMessageCode.CREATED, "id-1");
        assertEquals(HttpStatus.CREATED, entity.getStatusCode());
        assertNotNull(entity.getBody());
        assertEquals(ResponseMessageCode.CREATED, entity.getBody().getCode());
        assertEquals("id-1", entity.getBody().getData());
    }

    @Test
    void globalExceptionHandler_shouldReturnErrorCodeAndLocalizedMessage() {
        var entity = exceptionHandler.handleBusinessException(
                new BaseBusinessException(CommonErrorCode.RESOURCE_NOT_FOUND));
        assertEquals(HttpStatus.NOT_FOUND, entity.getStatusCode());
        assertNotNull(entity.getBody());
        assertEquals("COMMON_RESOURCE_NOT_FOUND", entity.getBody().getCode());
        assertNotNull(entity.getBody().getMessage());
    }
}
