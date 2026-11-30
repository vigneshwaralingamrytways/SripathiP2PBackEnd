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
import com.rytways.model.CustomerMaster;
import com.rytways.model.DocumentTableForKyc;
import com.rytways.model.KycDocumentList;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.DocumentTableForKycRepo;
import com.rytways.repository.KycDocumentListRepo;
import com.rytways.specifications.CountrySpec;
import com.rytways.specifications.KycDocumentListSpecification;

@Service
public class KycDocsUploadService {

	@Value("${docReportUploadPath}") // configurable root folder
	private String uploadRoot;

	private KycDocumentListRepo kycRepo;

	private DocumentTableForKycRepo docRepo;

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	public void KycService(KycDocumentListRepo kycRepo, DocumentTableForKycRepo docRepo) {
		this.kycRepo = kycRepo;
		this.docRepo = docRepo;
	}

	public List<KycDocsWithUploadDTO> getChecklist(Long customerId) {
		List<Object[]> rows = kycRepo.findChecklistWithUploads(customerId);
		List<KycDocsWithUploadDTO> out = new ArrayList<>();
		for (Object[] r : rows) {
			out.add(new KycDocsWithUploadDTO(((Number) r[0]).longValue(), // kycDocId
					(String) r[1], // fileName
					r[2] == null ? null : ((Number) r[2]).longValue(), // uploadedDocumentId
					r[3] == null ? null : r[3].toString(), // generatedFileName
					r[4] == null ? null : r[4].toString(), // filePath
					r[5] == null ? null : r[5].toString(), // mimeType
					r[6] == null ? null : ((java.sql.Timestamp) r[6]).toLocalDateTime(), // uploadedOn
					r[7] == null ? null : r[7].toString() // isMandatory
			));
		}
		return out;
	}

	public DocumentTableForKyc upload(Long kycDocId, Long customerId, MultipartFile file) throws IOException {
		String original = file.getOriginalFilename();
		String ext = (original != null && original.contains(".")) ? original.substring(original.lastIndexOf('.') + 1)
				: "bin";

		// Check if document already exists for this KYC document & customer
		Optional<DocumentTableForKyc> existingOpt = docRepo.findByKycDocIdAndCustomerId(kycDocId, customerId);	
		Optional<KycDocumentList> getKycDoc= kycRepo.findById(kycDocId);		

		DocumentTableForKyc doc;
		String generated;

		if (existingOpt.isPresent()) {
			doc = existingOpt.get();
			generated = doc.getGeneratedFileName(); // reuse old name
			Path oldPath = Paths.get(doc.getFilePath());
			if (Files.exists(oldPath)) {
				Files.delete(oldPath); // delete old file
			}
		} else {
			doc = new DocumentTableForKyc();
			doc.setKycDocId(kycDocId);
			doc.setCustomerId(customerId);
//            doc.setCustomerType(customerType);
			doc.setCreatedAt(LocalDateTime.now());
			generated = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().replace("-", "")
					+ (ext.isEmpty() ? "" : "." + ext);
		}

		// Create directory path
		Path dir = Paths.get(uploadRoot, "kyc", String.valueOf(customerId));
		Files.createDirectories(dir);

		// Copy new file
		Path dest = dir.resolve(generated);
		Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);

		// Update DB fields
		doc.setOriginalFileName(original);
		doc.setGeneratedFileName(generated);
		doc.setFilePath(dest.toAbsolutePath().toString());
		doc.setMimeType(file.getContentType());
		if(getKycDoc.isPresent())
			doc.setIsMandatory(getKycDoc.get().getIsMandatory());

		doc = docRepo.save(doc);
		
		List<DocumentTableForKyc> uploadedDocs = docRepo.findByCustomerId(customerId);
		List<KycDocumentList> mandatoryDocs= kycRepo.findByIsMandatory("Yes");
		
		 boolean allMandatoryUploaded = mandatoryDocs.stream()
		            .allMatch(mDoc -> uploadedDocs.stream()
		                    .anyMatch(uDoc -> uDoc.getKycDocId().equals(mDoc.getId())));
		 
		if(allMandatoryUploaded) {
			Optional<CustomerMaster> custOpt = customerRepository.findById(customerId);
			if (custOpt.isPresent()) {
				CustomerMaster cust = custOpt.get();
				if (cust.getKycStatus().equalsIgnoreCase("Pending")) {
					cust.setKycStatus("Inprogress");
					customerRepository.save(cust);
				}
			}
		}	

		return doc;
	}

	public ResourceWithName download(Long documentId) throws IOException {
		DocumentTableForKyc d = docRepo.findById(documentId)
				.orElseThrow(() -> new FileNotFoundException("Document not found"));

		Path p = Paths.get(d.getFilePath());
		if (!Files.exists(p))
			throw new FileNotFoundException("File missing on disk");

		byte[] bytes = Files.readAllBytes(p);
		return new ResourceWithName(bytes, d.getOriginalFileName(), d.getMimeType());
	}

	public void delete(Long documentId) throws IOException {
		DocumentTableForKyc d = docRepo.findById(documentId)
				.orElseThrow(() -> new FileNotFoundException("Document not found"));

		Path p = Paths.get(d.getFilePath());
		if (Files.exists(p))
			Files.delete(p);

		docRepo.delete(d);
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

	public KycDocumentList create(KycDocumentList kycDocumentList) {
		return kycRepo.save(kycDocumentList);
	}

	public List<KycDocumentList> listAll() {
		return kycRepo.findAll();
	}

	public List<KycDocumentList> search(KycDocumentList kycDocumentList) {
		Specification<KycDocumentList> spec = Specification
				.where(KycDocumentListSpecification.fileName(kycDocumentList.getFileName()));

		return kycRepo.findAll(spec);
	}

//	public List<CustomerMaster> getOnlyValidKyc(List<Long> customerIds) {
//		
//		List<CustomerMaster> pendingCustomers = customerRepository.findAllById(customerIds);
//		
//		List<Object[]> results = docRepo.findRequiredDocsForAll(customerIds);
//
//        // Step 4: Group documents by customerId
//        Map<Long, Set<String>> customerDocsMap = new HashMap<>();
//        for (Object[] row : results) {
//            Long customerId = (Long) row[0];
//            String fileName = (String) row[1];
//
//            customerDocsMap
//                .computeIfAbsent(customerId, k -> new HashSet<>())
//                .add(fileName);
//        }
//
//        // Step 5: Keep only customers with both PAN & GST
//        Set<Long> validCustomerIds = customerDocsMap.entrySet().stream()
//                .filter(e -> e.getValue().contains("PAN") && e.getValue().contains("GST"))
//                .map(Map.Entry::getKey)
//                .collect(Collectors.toSet());
//
//        // Step 6: Filter pending customers
//        return pendingCustomers.stream()
//                .filter(c -> validCustomerIds.contains(c.getId()))
//                .collect(Collectors.toList());
//	}
}
