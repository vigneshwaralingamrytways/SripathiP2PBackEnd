package com.rytways.scheduler;

import java.time.LocalDate;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.rytways.service.ConsolidatedInvoiceService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ConsolidatedInvoiceScheduler {

	private final ConsolidatedInvoiceService service;

	// ? Runs on 1st day of every month at 1 AM
//    @Scheduled(cron = "0 0 1 1 * ?")
//	@Scheduled(cron = "0 21 15 * * ?")
	public void runMonthlyStagingJob() {

		// ?? Get previous month range
		LocalDate now = LocalDate.now();

		LocalDate startDate = now.minusMonths(1).withDayOfMonth(1);
		LocalDate endDate = now.withDayOfMonth(1).minusDays(1);

		System.out.println("Running staging for: " + startDate + " to " + endDate);

		service.generateStagingData(startDate, endDate);
//		System.out.println("Running staging for: " + startDate.getMonthValue() + " to " + startDate.getYear());
		service.generateMonthlyCreditNote(startDate.getMonthValue(), startDate.getYear());
	}
}