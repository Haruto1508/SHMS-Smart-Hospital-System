package com.shms.common.exception;

import com.shms.common.i18n.MessageResolver;
import com.shms.common.response.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final MessageResolver resolver = createResolver();
    private final GlobalExceptionHandler globalHandler = new GlobalExceptionHandler(resolver);
    private final SecurityExceptionHandler securityHandler = new SecurityExceptionHandler(resolver);
    private final PersistenceExceptionHandler persistenceHandler = new PersistenceExceptionHandler(resolver);

    private static MessageResolver createResolver() {
        ResourceBundleMessageSource source = new ResourceBundleMessageSource();
        source.setBasename("messages");
        source.setDefaultEncoding("UTF-8");
        source.setDefaultLocale(Locale.ENGLISH);
        return new MessageResolver(source);
    }

    @Test
    void returns404ForUnknownResource() {
        NoResourceFoundException ex = new NoResourceFoundException(HttpMethod.GET, "api/v1/unknown");
        ResponseEntity<ApiResponse<Void>> res = globalHandler.handleNoResourceFound(ex);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(res.getBody()).isNotNull();
        assertThat(res.getBody().getCode()).isEqualTo(CommonErrorCode.RESOURCE_NOT_FOUND.getCode());
    }

    @Test
    void returns403ForAccessDenied() {
        ResponseEntity<ApiResponse<Void>> res = securityHandler.handleAccessDenied(new AccessDeniedException("denied"));
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(res.getBody()).isNotNull();
        assertThat(res.getBody().getCode()).isEqualTo(CommonErrorCode.FORBIDDEN.getCode());
    }

    @Test
    void returns409ForIntegrityAndOptimisticLockConflicts() {
        ResponseEntity<ApiResponse<Void>> dup = persistenceHandler.handleDataIntegrity(
                new DataIntegrityViolationException("duplicate key"));
        ResponseEntity<ApiResponse<Void>> lock = persistenceHandler.handleOptimisticLock(
                new OptimisticLockingFailureException("version mismatch"));
        assertThat(dup.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(dup.getBody().getCode()).isEqualTo(CommonErrorCode.CONFLICT.getCode());
        assertThat(lock.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(lock.getBody().getCode()).isEqualTo(CommonErrorCode.CONFLICT.getCode());
    }
}
