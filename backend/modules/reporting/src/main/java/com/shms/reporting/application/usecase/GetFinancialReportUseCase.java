package com.shms.reporting.application.usecase;

import com.shms.common.response.PageResponse;
import com.shms.common.util.PaginationUtils;
import com.shms.reporting.domain.model.DailyFinancialStats;
import com.shms.reporting.infrastructure.persistence.DailyFinancialStatsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class GetFinancialReportUseCase {

    private final DailyFinancialStatsRepository repository;

    @Transactional(readOnly = true)
    public PageResponse<DailyFinancialStats> execute(LocalDate from, LocalDate to, Pageable pageable) {
        return PaginationUtils.fromPage(
                repository.findByStatDateBetweenOrderByStatDateDesc(from, to, pageable), r -> r);
    }
}
