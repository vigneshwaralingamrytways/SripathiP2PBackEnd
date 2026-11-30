package com.rytways.service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.CountryMaster;
import com.rytways.model.CurrencyMaster;
import com.rytways.repository.CountryRepository;
import com.rytways.repository.CurrencyMasterRepo;
import com.rytways.specifications.CountrySpec;

@Component
@Service
@Transactional
public class CountryService {

	@Autowired
	private CountryRepository CountryRepo;

	@Autowired
	private CurrencyMasterRepo currencyMasterRepo;

	public List<LoadOptionsStringDto> loadcountryOptions() {
		List<CountryMaster> countryList = CountryRepo.findAll();
		List<LoadOptionsStringDto> dtoList = new ArrayList<>();
		if (!countryList.isEmpty()) {
			for (CountryMaster country : countryList) {
				LoadOptionsStringDto loadDto = new LoadOptionsStringDto(); // Move inside the loop

				loadDto.setLabel(country.getCountryName());
				loadDto.setValue(country.getCountryName());

				dtoList.add(loadDto); // Add each instance to the list
			}
		}
		return dtoList;
	}

	public List<LoadOptionIntegerDto> loadcountryOpts() {

		List<CountryMaster> countryList = CountryRepo.findAll();
		List<LoadOptionIntegerDto> dtoList = new ArrayList<>();
		if (!countryList.isEmpty()) {
			for (CountryMaster country : countryList) {
				LoadOptionIntegerDto loadDto = new LoadOptionIntegerDto(); // Move inside the loop

				loadDto.setLabel(country.getCountryName());
				loadDto.setValue(country.getCountryId());

				dtoList.add(loadDto); // Add each instance to the list
			}
		}
		return dtoList;

	}

	public CountryMaster save(CountryMaster countryMaster) {

		boolean isDuplicate = CountryRepo.existsByCountryName(countryMaster.getCountryName());
		if(isDuplicate) {
			throw new IllegalArgumentException("Country Name Must be unique");
		}
		countryMaster = CountryRepo.save(countryMaster);
        Optional<CurrencyMaster> currency = currencyMasterRepo.findById(countryMaster.getCurrencyId());
        if(currency.isPresent()) {
        	countryMaster.setCurrency(currency.get());
        }
		return countryMaster;
	}

	public List<CountryMaster> getCountry(CountryMaster countryMaster) {

		Specification spec1 = CountrySpec.countryNameLike(countryMaster.getCountryName());

		Specification spec = Specification.where(spec1);

		return CountryRepo.findAll(spec);
	}

	public List<CountryMaster> createNewCountries(MultipartFile file) {
		List<CountryMaster> countires = new ArrayList<CountryMaster>();
		try (InputStream stream = file.getInputStream(); Workbook book = new XSSFWorkbook(stream);) {
			Sheet sheet = book.getSheetAt(0);
			for (int row = 1; row <= sheet.getLastRowNum(); row++) {
				Row rows = sheet.getRow(row);
				if (rows == null)
					continue;
				CountryMaster country = new CountryMaster();
//				Cell cell1 = rows.getCell(0);
//				if (cell1 == null || cell1.toString().isEmpty())
//					continue;
//				country.setIsoCodeAlpha2((cell1.toString()));
//
//				Cell cell2 = rows.getCell(1);
//				if (cell2 == null || cell2.toString().isEmpty())
//					continue;
//				country.setIsoCodeAlpha3((cell2.toString()));

				Cell cell1 = rows.getCell(0);
				if (cell1 == null || cell1.toString().isEmpty())
					continue;

				boolean isDuplicate = CountryRepo.existsByCountryName(cell1.toString().trim());
				if (isDuplicate)
					continue;
				country.setCountryName((cell1.toString()));
				Cell cell2 = rows.getCell(1);
				if (cell2 == null || cell2.toString().isEmpty())
					continue;

				Optional<CurrencyMaster> currency = currencyMasterRepo.findByCurrencyName(cell2.toString().trim());
				if (!currency.isPresent())
					continue;

				country.setCurrencyId(currency.get().getCurrencyId());

				country = CountryRepo.save(country);
				country.setCurrency(currency.get());
				countires.add(country);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return countires;
	}

	public String delete(CountryMaster countryMaster) {
		CountryRepo.delete(countryMaster);
		return "Deleted Successfully";
	}

}
