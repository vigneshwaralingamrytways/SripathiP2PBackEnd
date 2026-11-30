package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.DoHdr;
import com.rytways.service.DoHdrService;

@RestController
@RequestMapping("/doHdr")
public class DoHdrController {

	@Autowired
	private DoHdrService doHdrService;

	@PostMapping("/create")
	public DoHdr create(@RequestBody DoHdr doHdr) {
		return doHdrService.create(doHdr);
	}

//	@PostMapping("/createFromDispatch/{dispatchOrderHdrId}")
//	public ResponseEntity<List<DoHdr>> createFromDispatch(@PathVariable Long dispatchOrderHdrId) {
//		List<DoHdr> saved = doHdrService.createFromDispatch(dispatchOrderHdrId);
//		if (saved == null) {
//			return ResponseEntity.notFound().build();
//		}
//		return ResponseEntity.ok(saved);
//	}

	@PostMapping("/createFromDispatch")
	public ResponseEntity<List<DoHdr>> createFromDispatch(@RequestBody DoHdr doHdr) {
		List<DoHdr> saved = doHdrService.createFromDispatch(doHdr);
		if (saved == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(saved);
	}

	@PutMapping("/update/{doHdrId}")
	public ResponseEntity<DoHdr> update(@PathVariable Long doHdrId, @RequestBody DoHdr doHdr) {
		DoHdr updated = doHdrService.update(doHdrId, doHdr);
		if (updated == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(updated);
	}

	@DeleteMapping("/delete/{doHdrId}")
	public ResponseEntity<Void> delete(@PathVariable Long doHdrId) {
		if (!doHdrService.delete(doHdrId)) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/getAll")
	public List<DoHdr> getAll() {
		return doHdrService.getAll();
	}

	@GetMapping("/getByDoHdrId/{doHdrId}")
	public ResponseEntity<DoHdr> getByDispatchOrderHdrId(@PathVariable Long doHdrId) {
		DoHdr list = doHdrService.getByDoHdrId(doHdrId);
		if (list == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(list);
	}
}