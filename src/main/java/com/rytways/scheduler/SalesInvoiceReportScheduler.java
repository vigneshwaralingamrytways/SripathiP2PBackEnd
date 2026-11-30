package com.rytways.scheduler;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.rytways.service.SalesInvoiceDispatchReportTrackingService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SalesInvoiceReportScheduler {

	@Autowired
	private SalesInvoiceDispatchReportTrackingService salesInvoiceDispatchReportTrackingService;

	@Scheduled(cron = "0 1 0 * * ?")
	public void runMonthlyStagingJob() {

		LocalDate endDate = LocalDate.now();
		LocalDate startDate = endDate.minusDays(30);

		salesInvoiceDispatchReportTrackingService.generateStagingData(startDate, endDate);
	}
}
