package com.shms.reporting.application.usecase;

import com.shms.common.response.PageResponse;
import com.shms.common.util.PaginationUtils;
import com.shms.reporting.domain.model.DailyOperationalStats;
import com.shms.reporting.infrastructure.persistence.DailyOperationalStatsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class GetOperationalReportUseCase {

    private final DailyOperationalStatsRepository repository;

    @Transactional(readOnly = true)
    public PageResponse<DailyOperationalStats> execute(LocalDate from, LocalDate to, Pageable pageable) {
        return PaginationUtils.fromPage(
                repository.findByStatDateBetweenOrderByStatDateDesc(from, to, pageable), r -> r);
    }
}
