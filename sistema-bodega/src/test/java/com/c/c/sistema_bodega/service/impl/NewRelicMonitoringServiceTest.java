package com.c.c.sistema_bodega.service.impl;

import com.newrelic.api.agent.NewRelic;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NewRelicMonitoringServiceTest {

    @InjectMocks
    private NewRelicMonitoringService monitoringService;

    private MockedStatic<NewRelic> mockedNewRelic;

    @BeforeEach
    void setUp() {
        mockedNewRelic = mockStatic(NewRelic.class);
    }

    @AfterEach
    void tearDown() {
        mockedNewRelic.close();
    }

    @Test
    @DisplayName("Debería llamar a NewRelic.addCustomParameter para valores numéricos")
    void logCustomParameter_DeberiaLlamarConNumero() {
        // When
        monitoringService.logCustomParameter("test_key", 123);

        // Then
        mockedNewRelic.verify(() -> NewRelic.addCustomParameter("test_key", (Number) 123));
    }

    @Test
    @DisplayName("Debería llamar a NewRelic.addCustomParameter para valores de texto")
    void logCustomParameter_DeberiaLlamarConString() {
        // When
        monitoringService.logCustomParameter("test_key", "test_value");

        // Then
        mockedNewRelic.verify(() -> NewRelic.addCustomParameter("test_key", "test_value"));
    }

    @Test
    @DisplayName("Debería llamar a NewRelic.addCustomParameter con String.valueOf para otros tipos")
    void logCustomParameter_DeberiaLlamarConStringValueOfParaOtros() {
        // When
        Object otherValue = new Object();
        monitoringService.logCustomParameter("test_key", otherValue);

        // Then
        mockedNewRelic.verify(() -> NewRelic.addCustomParameter("test_key", String.valueOf(otherValue)));
    }

    @Test
    @DisplayName("Debería llamar a NewRelic.noticeError al registrar una excepción")
    void recordException_DeberiaLlamarANoticeError() {
        // Given
        Throwable error = new RuntimeException("Test Error");

        // When
        monitoringService.recordException(error);

        // Then
        mockedNewRelic.verify(() -> NewRelic.noticeError(error));
    }
}
