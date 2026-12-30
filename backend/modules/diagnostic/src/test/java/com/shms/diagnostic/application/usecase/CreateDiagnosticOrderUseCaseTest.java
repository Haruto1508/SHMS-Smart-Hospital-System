package com.shms.diagnostic.application.usecase;

import com.shms.diagnostic.domain.model.DiagnosticOrder;
import com.shms.diagnostic.infrastructure.persistence.DiagnosticOrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateDiagnosticOrderUseCaseTest {

    @Mock
    private DiagnosticOrderRepository orderRepository;

    @InjectMocks
    private CreateDiagnosticOrderUseCase useCase;

    @Test
    void execute_shouldBlockPrepayAndReadyPostpay() {
        when(orderRepository.existsByServiceRequestId(any())).thenReturn(false);
        when(orderRepository.save(any(DiagnosticOrder.class))).thenAnswer(inv -> inv.getArgument(0));

        DiagnosticOrder prepay = useCase.execute(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "LAB", "PREPAY");
        DiagnosticOrder postpay = useCase.execute(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "RAD", "POSTPAY");

        assertEquals("BLOCKED", prepay.getStatus());
        assertEquals("READY", postpay.getStatus());
    }
}
