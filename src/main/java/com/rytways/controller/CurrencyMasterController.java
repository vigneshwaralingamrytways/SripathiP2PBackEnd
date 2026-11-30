package com.rytways.controller;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.CurrencyMaster;
import com.rytways.repository.CurrencyMasterRepo;
import com.rytways.service.CategoriesService;
import com.rytways.service.CurrencyMasterService;

@RestController
@RequestMapping("/currencyMaster")
public class CurrencyMasterController {

	@Autowired
	CategoriesService catService;

	@Value("${docReportUploadPath}")
	String path;

	private final CurrencyMasterService currencyMasterService;

	@Autowired
	private CurrencyMasterRepo currencyMasterRepo;

	@Autowired
	public CurrencyMasterController(CurrencyMasterService currencyMasterService) {
		this.currencyMasterService = currencyMasterService;
	}

	@PostMapping("/create")
	public CurrencyMaster createCurrencyMaster(@RequestBody CurrencyMaster currencyMaster) {
		return currencyMasterService.save(currencyMaster);
	}

	@PostMapping("/update")
	public CurrencyMaster updateCurrencyMaster(@RequestBody CurrencyMaster currencyMaster) {
		return currencyMasterService.update(currencyMaster);
	}

	@PostMapping("/listAll")
	public List<CurrencyMaster> loadAll(@RequestBody CurrencyMaster currencyMaster) throws IOException {
		return currencyMasterRepo.findAll();
	}

	@GetMapping("/loadOptions")
	public ResponseEntity<List<LoadOptionIntegerDto>> loadUomOptions() {

		List<LoadOptionIntegerDto> uom = currencyMasterRepo.findLoadOptions();

		return new ResponseEntity<>(uom, HttpStatus.OK);
	}

	@PostMapping("/loadOptionsStringDTO")
	public ResponseEntity<List<LoadOptionsStringDto>> loadOptionsStringDTO() {

		return new ResponseEntity<>(currencyMasterService.loadOptionsStringDTO(), HttpStatus.OK);
	}

	@PostMapping("/getById")
	public ResponseEntity<CurrencyMaster> loadsuppliersById(@RequestBody CurrencyMaster currency) {

		Optional<CurrencyMaster> suppliers = currencyMasterRepo.findById(currency.getCurrencyId());
		if (suppliers.isPresent()) {
			return new ResponseEntity<>(suppliers.get(), HttpStatus.OK);
		} else {
			return new ResponseEntity<>(currency, HttpStatus.OK);
		}
	}

	@PostMapping("/getByCurrencyName")
	public ResponseEntity<CurrencyMaster> loadCurrencyById(@RequestBody CurrencyMaster currency) {

		System.out.println("currency Name" + currency.getCurrencyName());
		Optional<CurrencyMaster> suppliers = currencyMasterRepo.findByCurrencyName(currency.getCurrencyName());
		if (suppliers.isPresent()) {
			return new ResponseEntity<>(suppliers.get(), HttpStatus.OK);
		} else {
			return new ResponseEntity<>(currency, HttpStatus.OK);
		}
	}

	@PostMapping("/saveRate")
	public ResponseEntity<CurrencyMaster> saveCurrencyById(@RequestBody CurrencyMaster currency) {

		Optional<CurrencyMaster> curren = currencyMasterRepo.findById(currency.getCurrencyId());

		curren.get().setConversionRate(currency.getConversionRate());
		currencyMasterRepo.save(curren.get());

		if (curren.isPresent()) {
			curren.get().setConversionRate(currency.getConversionRate());
			currencyMasterRepo.save(curren.get());
			return new ResponseEntity<>(curren.get(), HttpStatus.OK);
		} else {
			return new ResponseEntity<>(currency, HttpStatus.OK);
		}
	}

	@PostMapping("/delete")
	public ResponseEntity<String> delete(@RequestBody CurrencyMaster currencyMaster) {
		return new ResponseEntity<String>(currencyMasterService.delete(currencyMaster), HttpStatus.OK);
	}

	@PostMapping("/upload")
	public ResponseEntity<List<CurrencyMaster>> createNewCurrencies(@RequestParam("file") MultipartFile file) {
		return new ResponseEntity<List<CurrencyMaster>>(currencyMasterService.createNewCurrencies(file), HttpStatus.OK);
	}

	@PostMapping("/getExcelTemplate/{fileName}")
	public ResponseEntity<Resource> downloadFile(@PathVariable String fileName) throws IOException {

		try {

			File file = new File(path + "currency/" + fileName);
			Path path = Paths.get(file.getAbsolutePath());
			ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(path));

			return ResponseEntity.ok().headers(this.headers(fileName)).contentLength(file.length())
					.contentType(MediaType.parseMediaType("application/octet-stream")).body(resource);
		} catch (MalformedURLException e) {
			return ResponseEntity.notFound().build();
		}
	}

	private HttpHeaders headers(String name) {

		HttpHeaders header = new HttpHeaders();
		header.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + name);
		header.add("Cache-Control", "no-cache, no-store, must-revalidate");
		header.add("Pragma", "no-cache");
		header.add("Expires", "0");
		return header;

	}

	@PostMapping("/search")
	public ResponseEntity<List<CurrencyMaster>> searchCurrency(@RequestBody CurrencyMaster currencyMaster) {
		return new ResponseEntity<List<CurrencyMaster>>(currencyMasterService.searchCurrency(currencyMaster),
				HttpStatus.OK);
	}

}
