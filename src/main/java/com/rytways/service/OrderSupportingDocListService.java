package com.rytways.service;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.rytways.dto.KycDocsWithUploadDTO;
import com.rytways.dto.OrderSupportDocDTO;
import com.rytways.model.CustomerMaster;
import com.rytways.model.DocumentTableForKyc;
import com.rytways.model.KycDocumentList;
import com.rytways.model.OrderSupportingDocList;
import com.rytways.model.PaymentTermsForCO;
import com.rytways.model.ReviewOrderDocList;
import com.rytways.repository.OrderSupportingDocListRepo;
import com.rytways.repository.ReviewOrderDocListRepo;
import com.rytways.service.KycDocsUploadService.ResourceWithName;
import com.rytways.specifications.KycDocumentListSpecification;
import com.rytways.specifications.OrderSupportingDocListSpecification;
import com.rytways.specifications.PaymentTermsForCoSpecification;

@Service
public class OrderSupportingDocListService {

	@Value("${docReportUploadPath}") // configurable root folder
	private String uploadRoot;

	@Autowired
	private OrderSupportingDocListRepo orderSupportingDocListRepo;

	@Autowired
	private ReviewOrderDocListRepo reviewOrderDocListRepo;

	public OrderSupportingDocList create(OrderSupportingDocList kycDocumentList) {
		return orderSupportingDocListRepo.save(kycDocumentList);
	}

	public List<OrderSupportingDocList> listAll() {
		return orderSupportingDocListRepo.findAll();
	}

	public List<OrderSupportDocDTO> getChecklist(String orderType, Long customerId) {
		List<Object[]> rows = orderSupportingDocListRepo.findChecklistWithUploads(orderType, customerId);
		List<OrderSupportDocDTO> out = new ArrayList<>();
		for (Object[] r : rows) {
			out.add(new OrderSupportDocDTO(((Number) r[0]).longValue(), // kycDocId
					(String) r[1], // fileName
					(String) r[2], // sub type
					r[3] == null ? null : ((Number) r[3]).longValue(), // uploadedDocumentId
					r[4] == null ? null : r[4].toString(), // generatedFileName
					r[5] == null ? null : r[5].toString(), // filePath
					r[6] == null ? null : r[6].toString(), // mimeType
					r[7] == null ? null : ((java.sql.Timestamp) r[7]).toLocalDateTime() // uploadedOn
			));
		}
		return out;
	}

	public ReviewOrderDocList upload(Long orderDocId, Long customerId, String orderType, MultipartFile file,String orderOrInvoiceNo)
			throws IOException {
		String original = file.getOriginalFilename();
		String ext = (original != null && original.contains(".")) ? original.substring(original.lastIndexOf('.') + 1)
				: "bin";

		// Check if document already exists for this KYC document & customer
		Optional<ReviewOrderDocList> existingOpt = reviewOrderDocListRepo.findByOrderDocIdAndCustomerId(orderDocId,
				customerId);

		ReviewOrderDocList doc;
		String generated;

		if (existingOpt.isPresent()) {
			doc = existingOpt.get();
			generated = doc.getGeneratedFileName(); // reuse old name
			Path oldPath = Paths.get(doc.getFilePath());
			if (Files.exists(oldPath)) {
				Files.delete(oldPath); // delete old file
			}
		} else {
			doc = new ReviewOrderDocList();
			doc.setOrderDocId(orderDocId);
			doc.setCustomerId(customerId);
			doc.setOrderType(orderType);
			doc.setOrderOrInvoiceNo(orderOrInvoiceNo);
			doc.setCreatedAt(LocalDateTime.now());
			generated = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().replace("-", "")
					+ (ext.isEmpty() ? "" : "." + ext);
		}

		// Create directory path
		Path dir = Paths.get(uploadRoot, "OrderBooking", orderType, String.valueOf(customerId));
		Files.createDirectories(dir);

		// Copy new file
		Path dest = dir.resolve(generated);
		Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);

		// Update DB fields
		doc.setOriginalFileName(original);
		doc.setGeneratedFileName(generated);
		doc.setFilePath(dest.toAbsolutePath().toString());
		doc.setMimeType(file.getContentType());
		doc = reviewOrderDocListRepo.save(doc);
		Optional<OrderSupportingDocList> orderDocList = orderSupportingDocListRepo.findById(orderDocId);
		if (orderDocList.isPresent())
			doc.setOrderSupportingDocList(orderDocList.get());
		return doc;
	}

	public ResourceWithName download(Long documentId) throws IOException {
		ReviewOrderDocList d = reviewOrderDocListRepo.findById(documentId)
				.orElseThrow(() -> new FileNotFoundException("Document not found"));

		Path p = Paths.get(d.getFilePath());
		if (!Files.exists(p))
			throw new FileNotFoundException("File missing on disk");

		byte[] bytes = Files.readAllBytes(p);
		return new ResourceWithName(bytes, d.getOriginalFileName(), d.getMimeType());
	}

	public void delete(Long documentId) throws IOException {
		ReviewOrderDocList d = reviewOrderDocListRepo.findById(documentId)
				.orElseThrow(() -> new FileNotFoundException("Document not found"));

		Path p = Paths.get(d.getFilePath());
		if (Files.exists(p))
			Files.delete(p);

		reviewOrderDocListRepo.delete(d);
	}

	// helper holder
	public static class ResourceWithName {
		public final byte[] bytes;
		public final String originalName;
		public final String mimeType;

		public ResourceWithName(byte[] b, String n, String m) {
			bytes = b;
			originalName = n;
			mimeType = m;
		}
	}

	public List<OrderSupportingDocList> searchOrderDocs(OrderSupportingDocList orderSupportingDocList) {
		List<Specification<OrderSupportingDocList>> specs = new ArrayList<>();

		if (orderSupportingDocList.getDocumentName() != null
				&& !orderSupportingDocList.getDocumentName().trim().isEmpty()) {
			specs.add(OrderSupportingDocListSpecification.documentName(orderSupportingDocList.getDocumentName()));
		}
		if (orderSupportingDocList.getOrderType() != null && !orderSupportingDocList.getOrderType().trim().isEmpty()) {
			specs.add(OrderSupportingDocListSpecification.orderType(orderSupportingDocList.getOrderType()));
		}

		Specification<OrderSupportingDocList> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return orderSupportingDocListRepo.findAll(combinedSpec);
	}
}
