package com.rytways.controller;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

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
import com.rytways.model.CountryMaster;
import com.rytways.repository.CountryRepository;
import com.rytways.service.CountryService;

@RestController
@RequestMapping("/country")
public class CountryConroller {

	@Value("${docReportUploadPath}")
	String path;

	@Autowired
	private CountryRepository CountryRepo;

	private final CountryService countryService;

	@Autowired
	public CountryConroller(CountryService countryService) {
		this.countryService = countryService;
	}

	@GetMapping("/loadOptions")
	public ResponseEntity<List<LoadOptionsStringDto>> loadCountryOptions() {

		List<LoadOptionsStringDto> countries = countryService.loadcountryOptions();

		return new ResponseEntity<>(countries, HttpStatus.OK);
	}

	@GetMapping("/loadCountryOptions")
	public ResponseEntity<List<LoadOptionIntegerDto>> loadCountryOpts() {

		List<LoadOptionIntegerDto> countries = countryService.loadcountryOpts();

		return new ResponseEntity<>(countries, HttpStatus.OK);
	}

	@PostMapping("/listAll")
	public List<CountryMaster> loadAll(@RequestBody CountryMaster countryMaster) throws IOException {

		String isSaved = "";

		List<CountryMaster> resultList = CountryRepo.findAll();

		return resultList;
	}

	@PostMapping("/create")
	public CountryMaster createCountryMaster(@RequestBody CountryMaster countryMaster) {

		String isSaved = "";

		countryMaster = countryService.save(countryMaster);

		return countryMaster;
	}

	@PostMapping("/searchCountry")
	public ResponseEntity<List<CountryMaster>> searchCountryMaster(@RequestBody CountryMaster countryMaster) {

		String isSaved = "";

		List<CountryMaster> orders = countryService.getCountry(countryMaster);

		return new ResponseEntity<>(orders, HttpStatus.OK);

	}

	@PostMapping("/upload")
	public ResponseEntity<List<CountryMaster>> createNewCountries(@RequestParam("file") MultipartFile file) {
		return new ResponseEntity<List<CountryMaster>>(countryService.createNewCountries(file), HttpStatus.OK);
	}

	@PostMapping("/getExcelTemplate/{fileName}")
	public ResponseEntity<Resource> downloadFile(@PathVariable String fileName) throws IOException {

		try {

			File file = new File(path + "country/" + fileName);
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

	@PostMapping("/delete")
	public ResponseEntity<String> delete(@RequestBody CountryMaster countryMaster) {
		return new ResponseEntity<String>(countryService.delete(countryMaster), HttpStatus.OK);
	}

}
