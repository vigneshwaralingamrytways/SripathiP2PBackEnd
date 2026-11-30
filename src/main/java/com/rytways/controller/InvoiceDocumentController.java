package com.rytways.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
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

import com.rytways.model.InvoiceDocuments;
import com.rytways.repository.InvoiceDocumentsRepo;

@RequestMapping("/invoiceDocuments")
@RestController
public class InvoiceDocumentController {

	@Autowired
	private InvoiceDocumentsRepo invoiceDocumentsRepo;
	
	@Value("${docReportUploadPath}") // configurable root folder
	private String uploadDir;

	@PostMapping("/getInvoiceDocsByTypeAndInvoiceId")
	private ResponseEntity<List<InvoiceDocuments>> getInvoiceDocsByTypeAndInvoiceId(
			@RequestBody InvoiceDocuments docs) {
		return new ResponseEntity<List<InvoiceDocuments>>(
				invoiceDocumentsRepo.findByDocumentTypeAndEntryId(docs.getDocumentType(), docs.getEntryId()),
				HttpStatus.OK);
	}

	/*
	 * ========================================================== 2?? UPLOAD
	 * DOCUMENTS ==========================================================
	 */
	@PostMapping(value = "/uploadDocs", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<List<InvoiceDocuments>> uploadDocs(
	        @RequestParam("files") MultipartFile[] files,
	        @RequestParam("description") String description,
	        @RequestParam("documentType") String documentType,
	        @RequestParam("entryId") Long entryId) throws IOException {

	    List<InvoiceDocuments> savedDocs = new ArrayList<>();

	    // ?? Create document type folder inside base directory
	    String folderPath = uploadDir + File.separator + documentType;
	    File folder = new File(folderPath);

	    if (!folder.exists()) {
	        folder.mkdirs(); // creates folder automatically
	    }

	    for (MultipartFile file : files) {

	        String uniqueFileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
	        Path filePath = Paths.get(folderPath, uniqueFileName);

	        Files.write(filePath, file.getBytes());

	        InvoiceDocuments doc = new InvoiceDocuments();
	        doc.setDescription(description);
	        doc.setDocumentType(documentType);
	        doc.setEntryId(entryId);
	        doc.setFileName(file.getOriginalFilename());
	        String originalFileName = file.getOriginalFilename();

	        String extension = "";
	        if (originalFileName != null && originalFileName.contains(".")) {
	            extension = originalFileName.substring(originalFileName.lastIndexOf(".") + 1);
	        }

	        doc.setType(extension.toLowerCase());
	        doc.setPath(filePath.toString());

	        savedDocs.add(invoiceDocumentsRepo.save(doc));
	    }

	    return ResponseEntity.ok(savedDocs);
	}

	/*
	 * ========================================================== 3?? DOWNLOAD
	 * DOCUMENT ==========================================================
	 */
	@PostMapping("/download/{id}")
	public ResponseEntity<?> downloadFile(@PathVariable Long id) throws IOException {

		InvoiceDocuments doc = invoiceDocumentsRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("File not found"));

		Path path = Paths.get(doc.getPath());
		byte[] data = Files.readAllBytes(path);

		ByteArrayResource resource = new ByteArrayResource(data);

		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + doc.getFileName() + "\"")
				.contentType(MediaType.parseMediaType(doc.getType())).contentLength(data.length).body(resource);
	}

	/*
	 * ========================================================== 4?? DELETE
	 * DOCUMENT (FILE + DB)
	 * ==========================================================
	 */
	@PostMapping("/delete")
	public ResponseEntity<?> deleteDocument(@RequestBody InvoiceDocuments request) {

		InvoiceDocuments doc = invoiceDocumentsRepo.findById(request.getId())
				.orElseThrow(() -> new RuntimeException("File not found"));

		File file = new File(doc.getPath());
		if (file.exists()) {
			file.delete();
		}

		invoiceDocumentsRepo.delete(doc);

		return new ResponseEntity<>("Deleted Successfully", HttpStatus.OK);
	}
}
