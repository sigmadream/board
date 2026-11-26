package com.sangkon.admin.config;

import com.sangkon.admin.service.VisitCounterService;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.event.annotation.BeforeTestMethod;

import static org.mockito.BDDMockito.given;

@TestConfiguration
public class GlobalControllerConfig {

    private final VisitCounterService visitCounterService = Mockito.mock(VisitCounterService.class);

    @Bean
    public VisitCounterService visitCounterService() {
        return visitCounterService;
    }

    @BeforeTestMethod
    public void securitySetup() {
        Mockito.reset(visitCounterService);
        given(visitCounterService.visitCount()).willReturn(0L);
    }

}
