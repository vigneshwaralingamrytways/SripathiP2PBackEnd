package com.rytways.scheduler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.service.DipatchReportTrackingService;

@Service
public class DipatchReportTrackingScheduler {

	@Autowired
	private DipatchReportTrackingService jobService;

	@Scheduled(cron = "0 0 6 * * *")
	@Transactional
	public void updateTrackingTable() {

		jobService.runTrackingJob();

	}
}
