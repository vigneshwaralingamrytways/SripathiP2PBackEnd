package com.rytways.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.rytways.dto.KycDocsWithUploadDTO;
import com.rytways.model.DocumentTableForKyc;
import com.rytways.model.KycDocumentList;
import com.rytways.service.KycDocsUploadService;

@RequestMapping("/kycDocument")
@RestController
public class KycDocsUploadController {

	private KycDocsUploadService service;

    @Autowired
    public void KycController(KycDocsUploadService service) {
        this.service = service;
    }
    
	//Kyc Docs List
	
	@PostMapping("/create")
	public ResponseEntity<KycDocumentList> create(@RequestBody KycDocumentList kycDocumentList){
		return new ResponseEntity<KycDocumentList>(service.create(kycDocumentList),HttpStatus.OK);
	}
	
	@PostMapping("/listAll")
	public ResponseEntity<List<KycDocumentList>> listAll(){
		return new ResponseEntity<List<KycDocumentList>>(service.listAll(),HttpStatus.OK);
	}
	
	@PostMapping("/search")
	public ResponseEntity<List<KycDocumentList>> search(@RequestBody KycDocumentList kycDocumentList){
		return new ResponseEntity<List<KycDocumentList>>(service.search(kycDocumentList),HttpStatus.OK);
	}
	
	//Document Table List

    // 1) Checklist (default doc names + upload status)
    @PostMapping("/getKycDocs/{customerType}/{customerId}")
    public List<KycDocsWithUploadDTO> getChecklist(@PathVariable Long customerId) {
        return service.getChecklist(customerId);
    }

    // 2) Upload
    @PostMapping("/upload")
    public ResponseEntity<KycDocsWithUploadDTO> upload(@RequestParam("kycDocId") Long kycDocId,
                                                      @RequestParam("customerId") Long customerId,
//                                                      @RequestParam("customerType") String customerType,
                                                      @RequestParam("file") MultipartFile file) throws IOException {
        DocumentTableForKyc d = service.upload(kycDocId, customerId, file);
        // return minimal info for UI to refresh the row
        KycDocsWithUploadDTO dto = new KycDocsWithUploadDTO(
                d.getKycDocId(), null, d.getId(), d.getGeneratedFileName(),
                d.getFilePath(), d.getMimeType(), d.getCreatedAt(),d.getIsMandatory()
        );
        return ResponseEntity.ok(dto);
    }

    // 3) Download
    @PostMapping("/download/{documentId}")
    public ResponseEntity<byte[]> download(@PathVariable Long documentId) throws IOException {
    	KycDocsUploadService.ResourceWithName r = service.download(documentId);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + (r.originalName == null ? "file" : r.originalName) + "\"")
                .header("Content-Type", r.mimeType == null ? "application/octet-stream" : r.mimeType)
                .body(r.bytes);
    }

    // 4) Delete
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) throws IOException {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
    
//    @PostMapping("/getOnlyValidKyc/{customerIds}")
//    public ResponseEntity<List<CustomerMaster>> getOnlyValidKyc(@PathVariable List<Long> customerIds){
//    	return new ResponseEntity<List<CustomerMaster>>(service.getOnlyValidKyc(customerIds),HttpStatus.OK);
//    }
}
