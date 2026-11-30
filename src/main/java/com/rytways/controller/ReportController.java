package com.rytways.controller;

import java.io.FileNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.model.CheckOutTransaction;
import com.rytways.model.PalletTransaction;
import com.rytways.model.PoMaster;
import com.rytways.model.ReelTransaction;
import com.rytways.model.ReleaseTrack;
import com.rytways.model.ReleaseTrackItems;
import com.rytways.model.StoresRequest;
import com.rytways.service.ReportService;

import net.sf.jasperreports.engine.JRException;

@RestController
@RequestMapping("/jasperReports")
public class ReportController {

	
	@Autowired
	 private ReportService reportService;
	
	
	@PostMapping("/palTransacReport")
    public ResponseEntity<String> generatepalTransacReport(@RequestBody PalletTransaction palletTransaction) throws JRException, FileNotFoundException {
        try {
            String filePath = reportService.exportReportTransaction(palletTransaction);
            return ResponseEntity.ok(filePath);
        } catch (FileNotFoundException e) {
            // Handle file not found exception
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error generating report");
        }
    }
	@PostMapping("/palCheckOutTransacReport")
    public ResponseEntity<String> generatepalCheckOutTransacReport(@RequestBody CheckOutTransaction palletTransaction) throws JRException, FileNotFoundException {
        try {
            String filePath = reportService.exportPalCheckOutTransaction(palletTransaction);
            return ResponseEntity.ok(filePath);
        } catch (FileNotFoundException e) {
            // Handle file not found exception
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error generating report");
        }
    }
	@PostMapping("/realTransacReport")
    public ResponseEntity<String> generateRealTransacReport(@RequestBody ReelTransaction reelTransaction) throws JRException, FileNotFoundException {
        try {
            String filePath = reportService.exportReportRealTransaction(reelTransaction);
            return ResponseEntity.ok(filePath);
        } catch (FileNotFoundException e) {
            // Handle file not found exception
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error generating report");
        }
    }
	
	
	
	// Migration
	
	@PostMapping("/materialReport")
    public ResponseEntity<String> generateMaterialReport(@RequestBody StoresRequest storesRequest) throws JRException, FileNotFoundException {
        try {
            String filePath = reportService.exportMaterialReport(storesRequest.getStoresRequestId());
            return ResponseEntity.ok(filePath);
        } catch (FileNotFoundException e) {
            // Handle file not found exception
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error generating report");
        }
    }
	
	/*
	
	@PostMapping("/report")
    public String generateReport(@RequestBody PoMaster poMaster) throws JRException, FileNotFoundException {
    			//getAvailableFonts();
                return reportService.exportReport(poMaster.getPoId());
    }
	*/
	
	@PostMapping("/report")
	public ResponseEntity<StreamingResponseBody> generateReport(@RequestBody PoMaster poMaster) throws JRException, FileNotFoundException {
	    StreamingResponseBody responseBody = reportService.exportReport(poMaster.getPoId());
	    return ResponseEntity.ok()
	            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=Document_Report_" + System.currentTimeMillis() + ".pdf")
	            .contentType(MediaType.APPLICATION_PDF) // Better to specify PDF
	            .body(responseBody);
	}
	
	
	@PostMapping("/releaseReport")
	public ResponseEntity<StreamingResponseBody> generateReportTest(@RequestBody ReleaseTrackItems release) throws JRException, FileNotFoundException {
	    StreamingResponseBody responseBody = reportService.exportReleaseReport(release);
	    return ResponseEntity.ok()
	            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=Document_Report_" + System.currentTimeMillis() + ".pdf")
	            .contentType(MediaType.APPLICATION_PDF) // Better to specify PDF
	            .body(responseBody);
	}
	
	@PostMapping("/releaseReportForEveryActivity")
	public ResponseEntity<StreamingResponseBody> generateReportForAllActivities(@RequestBody ReleaseTrack release) throws JRException, FileNotFoundException {
	    StreamingResponseBody responseBody = reportService.exportReleaseReportForAllActivities(release);
	    return ResponseEntity.ok()
	            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=Multi_Activity_Report_" + System.currentTimeMillis() + ".pdf")
	            .contentType(MediaType.APPLICATION_PDF)
	            .body(responseBody);
	}

}