package com.rytways.controller;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.rytways.model.QcComplaintDocument;
import com.rytways.model.QcComplaintHdr;
import com.rytways.repository.ComplaintDocumentRepo;
import com.rytways.repository.QcComplaintHdrRepo;

@RestController
@RequestMapping("/complaintDocs")
public class ComplaintDocumentController {

	@Value("${docReportUploadPath}")
	private String uploadPath;

	@Autowired
	private ComplaintDocumentRepo complaintDocumentRepo;

	@Autowired
	private QcComplaintHdrRepo complaintEntryRepo;

	@PostMapping("/uploadFiles")
	public Map<String, Object> uploadFiles(@RequestParam("files") MultipartFile[] files,
			@RequestParam("complaintEntryId") Long complaintEntryId, @RequestParam("remarks") String remarks,
			@RequestParam("entryType") String entryType, @RequestParam("updateBy") String updateBy) {

		Map<String, Object> response = new HashMap<>();
		List<QcComplaintDocument> savedDocs = new ArrayList<>();

		try {
			QcComplaintHdr entry = complaintEntryRepo.findById(complaintEntryId)
					.orElseThrow(() -> new IllegalArgumentException("Complaint Entry Id Not Found"));

			File directory = new File(uploadPath + entryType + "/" + entry.getComplaintId());
			if (!directory.exists()) {
				directory.mkdirs();
			}

			for (MultipartFile file : files) {
				if (file.isEmpty())
					continue;

				QcComplaintDocument docs = new QcComplaintDocument();
				docs.setComplaintEntryId(complaintEntryId);
				docs.setRemarks(remarks);
				docs.setEntryType(entryType);
				docs.setFileName(file.getOriginalFilename());
				docs.setUpdateBy(updateBy);

				String extension = "";
				if (file.getOriginalFilename() != null && file.getOriginalFilename().contains(".")) {
					extension = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".") + 1);
				}
				docs.setType(extension);

				// Save relative file path
				String filePath = uploadPath + entryType + "/" + entry.getComplaintId() + "/"
						+ file.getOriginalFilename();
				docs.setFilePath(filePath);

				// Save DB record
				docs = complaintDocumentRepo.save(docs);

				// Save file to folder
				file.transferTo(new File(directory, docs.getFileName()));

				savedDocs.add(docs);
			}

			response.put("complaintObj", savedDocs);
			response.put("message", "Files uploaded successfully");
			response.put("status", 1);

		} catch (Exception e) {
			e.printStackTrace();
			response.put("complaintObj", Collections.EMPTY_LIST);
			response.put("message", "File upload failed");
			response.put("status", 0);
		}

		Map<String, Object> retValues = new HashMap<>();
		retValues.put("retValues", response);
		return retValues;
	}

	@PostMapping("/downloadById/{docId}")
	public ResponseEntity<Resource> downloadByDocId(@PathVariable Long docId) {

		try {
			QcComplaintDocument doc = complaintDocumentRepo.findById(docId)
					.orElseThrow(() -> new IllegalArgumentException("Document not found"));

			// Build full path from stored filePath
			Path filePath = Paths.get(doc.getFilePath()).normalize();
			File file = filePath.toFile();

			if (!file.exists()) {
				return ResponseEntity.notFound().build();
			}

			Resource resource = new ByteArrayResource(Files.readAllBytes(filePath));

			return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
					.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + doc.getFileName() + "\"")
					.contentLength(file.length()).body(resource);

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.internalServerError().build();
		}
	}

	@PostMapping("/getDocs")
	public List<QcComplaintDocument> getDocsById(@RequestBody QcComplaintDocument complaintDocument) {

		Optional<List<QcComplaintDocument>> docs = complaintDocumentRepo
				.findByComplaintEntryIdAndEntryTypeOrderByUpdatedOn(complaintDocument.getComplaintEntryId(),
						complaintDocument.getEntryType());

		return docs.get();
	}

	@PostMapping("/deleteDocsById/{docId}")
	public ResponseEntity<String> delete(@PathVariable Long docId) {

		QcComplaintDocument doc = complaintDocumentRepo.findById(docId)
				.orElseThrow(() -> new IllegalArgumentException("Document not found"));

		try {
			// Build full file path
			String fullPath = doc.getFilePath();
			File file = new File(fullPath);

			// Delete physical file if exists
			if (file.exists()) {
				if (!file.delete()) {
					throw new RuntimeException("Failed to delete file from disk");
				}
			}

			// Delete DB record
			complaintDocumentRepo.deleteById(docId);

			return ResponseEntity.ok("Document deleted successfully");

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to delete document");
		}
	}

}
