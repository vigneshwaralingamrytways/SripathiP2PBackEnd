package com.rytways.controller;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.QcComplaintDetails;
import com.rytways.model.QcComplaintHdr;
import com.rytways.service.ComplaintEntryService;

@RestController
@RequestMapping("/quality-complaint")
public class ComplaintEntryController {

	@Autowired
	private ComplaintEntryService complaintEntryService;

	@PostMapping("/getNatureOfComplaints")
	public ResponseEntity<List<LoadOptionsDto>> getNatureOfComplaints() {
		return new ResponseEntity<List<LoadOptionsDto>>(complaintEntryService.getNatureOfComplaints(), HttpStatus.OK);
	}

	@PostMapping("/getComplaintStatus")
	public ResponseEntity<List<LoadOptionsDto>> getComplaintStatus() {
		return new ResponseEntity<List<LoadOptionsDto>>(complaintEntryService.getComplaintStatus(), HttpStatus.OK);
	}

//	@PostMapping("/loadProcessType")
//	public ResponseEntity<List<LoadOptionsDto>> loadProcessType() {
//		return new ResponseEntity<List<LoadOptionsDto>>(complaintEntryService.loadProcessType(), HttpStatus.OK);
//	}
	@PostMapping("/loadProcessType")
	public ResponseEntity<List<LoadOptionsDto>> loadProcessType(
			@RequestBody(required = false) Map<String, Object> body) {
		Long status = (body != null && body.get("currentStatus") != null)
				? Long.valueOf(body.get("currentStatus").toString())
				: 4L;
		return new ResponseEntity<List<LoadOptionsDto>>(complaintEntryService.loadProcessType(status), HttpStatus.OK);
	}
//	@PostMapping("/loadProcessType")
//	public ResponseEntity<Map<String, Object>> loadProcessType(
//			@RequestBody(required = false) Map<String, Object> body) {
//		Map<String, Object> response = new HashMap<>();
//		try {
//			Long status = (body != null && body.get("currentStatus") != null)
//					? Long.valueOf(body.get("currentStatus").toString())
//					: 4L;
//			ArrayList<LoadOptionsDto> data = complaintEntryService.loadProcessType(status);
//			response.put("status", 200);
//			response.put("message", "Process Types loaded successfully");
//			response.put("data", data);
//			return ResponseEntity.ok(response);
//		} catch (IllegalArgumentException e) {
//			response.put("status", 400);
//			response.put("message", e.getMessage());
//			return ResponseEntity.badRequest().body(response);
//		} catch (Exception e) {
//			response.put("status", 500);
//			StringWriter sw = new StringWriter();
//			e.printStackTrace(new PrintWriter(sw));
//			response.put("message", sw.toString());
//			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//		}
//	}

	@PostMapping("/loadComplaints")
	public ResponseEntity<List<QcComplaintHdr>> loadComplaints(@RequestBody QcComplaintHdr hdr) {
		return new ResponseEntity<List<QcComplaintHdr>>(complaintEntryService.loadComplaints(hdr), HttpStatus.OK);
	}

	@PostMapping("/loadComplaintsByMarketingPerson")
	public ResponseEntity<List<QcComplaintHdr>> loadComplaintsByMarketingPerson() {
		return new ResponseEntity<List<QcComplaintHdr>>(complaintEntryService.loadComplaintsByMarketingPerson(),
				HttpStatus.OK);
	}

	@PostMapping("/loadComplaintsByUser")
	public ResponseEntity<List<QcComplaintHdr>> loadComplaintsByUser(@RequestBody QcComplaintHdr hdr) {
		return new ResponseEntity<List<QcComplaintHdr>>(complaintEntryService.loadComplaintsByUser(hdr), HttpStatus.OK);
	}

	@PostMapping("/searchComplaints")
	public ResponseEntity<List<QcComplaintHdr>> searchComplaints(@RequestBody QcComplaintHdr hdr) {
		return new ResponseEntity<List<QcComplaintHdr>>(complaintEntryService.searchComplaints(hdr), HttpStatus.OK);
	}

	@PostMapping("/searchComplaintsByUser")
	public ResponseEntity<List<QcComplaintHdr>> searchComplaintsByUser(@RequestBody QcComplaintHdr hdr) {
		return new ResponseEntity<List<QcComplaintHdr>>(complaintEntryService.searchComplaintsByUser(hdr),
				HttpStatus.OK);
	}

	@PostMapping("/getAllCommentsByComplaintId/{complaintEntryId}")
	public ResponseEntity<List<QcComplaintDetails>> getAllCommentsByComplaintId(@PathVariable Long complaintEntryId) {
		return new ResponseEntity<List<QcComplaintDetails>>(
				complaintEntryService.getAllCommentsByComplaintId(complaintEntryId), HttpStatus.OK);
	}

	@PostMapping("/updateStatus")
	public ResponseEntity<QcComplaintHdr> updateStatus(@RequestBody QcComplaintHdr hdr) {
		return new ResponseEntity<QcComplaintHdr>(complaintEntryService.updateStatus(hdr), HttpStatus.OK);
	}

	@PostMapping("/modifyStatus")
	public ResponseEntity<QcComplaintHdr> modifyStatus(@RequestBody QcComplaintHdr hdr) {
		return new ResponseEntity<QcComplaintHdr>(complaintEntryService.modifyStatus(hdr), HttpStatus.OK);
	}

	@PostMapping("/approveComplaint")
	public ResponseEntity<QcComplaintHdr> approveComplaint(@RequestBody QcComplaintHdr hdr) {
		return new ResponseEntity<QcComplaintHdr>(complaintEntryService.approveComplaint(hdr), HttpStatus.OK);
	}

	@PostMapping("/updateStatusAck")
	public ResponseEntity<QcComplaintHdr> updateStatusAck(@RequestBody QcComplaintHdr hdr) {
		return new ResponseEntity<QcComplaintHdr>(complaintEntryService.updateStatusAck(hdr), HttpStatus.OK);
	}

	@PostMapping("/cancelComplaint")
	public ResponseEntity<QcComplaintHdr> cancelComplaint(@RequestBody QcComplaintHdr hdr) {
		return new ResponseEntity<QcComplaintHdr>(complaintEntryService.cancelComplaint(hdr), HttpStatus.OK);
	}

	@PostMapping("/create")
	public ResponseEntity<Map<String, Object>> complaintEntryService(@RequestBody QcComplaintHdr complaint) {
		Map<String, Object> response = new HashMap<>();
		try {
			QcComplaintHdr cmp = complaintEntryService.createComplaintEntry(complaint);
			response.put("status", 200);
			response.put("message", "Complaint Raised Successfully");
			response.put("data", cmp);
			return ResponseEntity.ok(response);
		} catch (IllegalArgumentException e) {
			response.put("status", 400);
			response.put("message", e.getMessage());
			return ResponseEntity.badRequest().body(response);
		} catch (Exception e) {
			response.put("status", 500);
//			response.put("message", e.getMessage());
			StringWriter sw = new StringWriter();
			e.printStackTrace(new PrintWriter(sw));
			response.put("message", sw.toString());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@PostMapping("/update")
	public ResponseEntity<Map<String, Object>> updateComplaintEntryService(@RequestBody QcComplaintHdr complaint) {
		Map<String, Object> response = new HashMap<>();
		try {
			QcComplaintHdr cmp = complaintEntryService.updateComplaintEntry(complaint);
			response.put("status", 200);
			response.put("message", "Complaint Updated Successfully");
			response.put("data", cmp);
			return ResponseEntity.ok(response);
		} catch (IllegalArgumentException e) {
			response.put("status", 400);
			response.put("message", e.getMessage());
			return ResponseEntity.badRequest().body(response);
		} catch (Exception e) {
			response.put("status", 500);
			response.put("message", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@PostMapping("/updateComplaintHdr")
	public ResponseEntity<Map<String, Object>> updateComplaintHdr(@RequestBody QcComplaintHdr complaint) {
		Map<String, Object> response = new HashMap<>();
		try {
			QcComplaintHdr cmp = complaintEntryService.updateComplaintHdr(complaint);
			response.put("status", 200);
			response.put("message", "Complaint Updated Successfully");
			response.put("data", cmp);
			return ResponseEntity.ok(response);
		} catch (IllegalArgumentException e) {
			response.put("status", 400);
			response.put("message", e.getMessage());
			return ResponseEntity.badRequest().body(response);
		} catch (Exception e) {
			response.put("status", 500);
			response.put("message", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@PostMapping("/setComments")
	public ResponseEntity<Map<String, Object>> setComments(@RequestBody QcComplaintHdr complaint) {
		Map<String, Object> response = new HashMap<>();
		try {
			QcComplaintHdr cmp = complaintEntryService.setComments(complaint);
			response.put("status", 200);
			response.put("message", "Comments Saved Successfully");
			response.put("data", cmp);
			return ResponseEntity.ok(response);
		} catch (IllegalArgumentException e) {
			response.put("status", 400);
			response.put("message", e.getMessage());
			return ResponseEntity.badRequest().body(response);
		} catch (Exception e) {
			response.put("status", 500);
			response.put("message", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@PostMapping("/updateComments")
	public ResponseEntity<Map<String, Object>> updateComments(@RequestBody QcComplaintDetails det) {
		Map<String, Object> response = new HashMap<>();
		try {
			QcComplaintDetails cmp = complaintEntryService.updateComments(det);
			response.put("status", 200);
			response.put("message", "Comments Saved Successfully");
			response.put("data", cmp);
			return ResponseEntity.ok(response);
		} catch (IllegalArgumentException e) {
			response.put("status", 400);
			response.put("message", e.getMessage());
			return ResponseEntity.badRequest().body(response);
		} catch (Exception e) {
			response.put("status", 500);
			response.put("message", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}
}
