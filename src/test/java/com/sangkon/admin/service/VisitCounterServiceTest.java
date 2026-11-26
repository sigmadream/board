package com.sangkon.admin.service;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("비즈니스 로직 - 방문자 집계")
class VisitCounterServiceTest {

    @DisplayName("집계 대상 뷰 엔드포인트의 요청 횟수를 합산해 반환한다.")
    @Test
    void givenRecordedTimers_whenCountingVisits_thenReturnsSumOfViewEndpoints() {
        // Given
        MeterRegistry registry = new SimpleMeterRegistry();
        registry.timer("http.server.requests", "uri", "/management/articles").record(10, TimeUnit.MILLISECONDS);
        registry.timer("http.server.requests", "uri", "/management/articles").record(20, TimeUnit.MILLISECONDS);
        registry.timer("http.server.requests", "uri", "/admin/members").record(15, TimeUnit.MILLISECONDS);
        registry.timer("http.server.requests", "uri", "/articles").record(5, TimeUnit.MILLISECONDS);
        VisitCounterService sut = new VisitCounterService(registry);

        // When
        long result = sut.visitCount();

        // Then
        assertThat(result).isEqualTo(3L);
    }

    @DisplayName("기록된 메트릭이 없으면 0을 반환한다.")
    @Test
    void givenNoMetrics_whenCountingVisits_thenReturnsZero() {
        // Given
        MeterRegistry registry = new SimpleMeterRegistry();
        VisitCounterService sut = new VisitCounterService(registry);

        // When
        long result = sut.visitCount();

        // Then
        assertThat(result).isZero();
    }

}
