package com.rytways.service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.CurrencyMaster;
import com.rytways.repository.CurrencyMasterRepo;
import com.rytways.specifications.CurrencyMasterSpecification;

@Service
public class CurrencyMasterService {

	@Autowired
	CurrencyMasterRepo currencyMasterRepo;

	public CurrencyMaster save(CurrencyMaster currencyMaster) {
		boolean isDuplicate = currencyMasterRepo.existsByCurrencyName(currencyMaster.getCurrencyName());
		if(isDuplicate) {
			throw new IllegalArgumentException("Currency Name Must be unique");
		}
		return currencyMasterRepo.save(currencyMaster);
	}

	public CurrencyMaster update(CurrencyMaster currencyMaster) {
		return currencyMasterRepo.save(currencyMaster);
	}

	public List<CurrencyMaster> createNewCurrencies(MultipartFile file) {
		List<CurrencyMaster> currencies = new ArrayList<CurrencyMaster>();
		try (InputStream stream = file.getInputStream(); Workbook book = new XSSFWorkbook(stream);) {
			Sheet sheet = book.getSheetAt(0);
			for (int row = 1; row <= sheet.getLastRowNum(); row++) {
				Row rows = sheet.getRow(row);
				if (rows == null)
					continue;
				CurrencyMaster currency = new CurrencyMaster();
				
				Cell cell1 = rows.getCell(0);
				if (cell1 == null || cell1.toString().isEmpty())
					continue;
				
				boolean isDuplicate = currencyMasterRepo.existsByCurrencyName(cell1.toString());
				if(isDuplicate) continue;
				currency.setCurrencyName(cell1.toString());
				
				Cell cell2 = rows.getCell(1);
				if (cell2 == null || cell2.toString().isEmpty())
					continue;
				currency.setCurrencyShortName(cell2.toString());
				
				Cell cell3 = rows.getCell(2);
				if (cell3 == null)
					continue;
				Float rateCon = (float)  cell3.getNumericCellValue();
				currency.setConversionRate(rateCon);
				
				currencyMasterRepo.save(currency);
				
				currencies.add(currency);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return currencies;
	}

	public String delete(CurrencyMaster currencyMaster) {
		currencyMasterRepo.delete(currencyMaster);
		return "Deleted Successfully";
	}
	
	public List<CurrencyMaster> searchCurrency(CurrencyMaster currencyMaster) {
		List<Specification<CurrencyMaster>> specs = new ArrayList<>();
		
		if (currencyMaster.getCurrencyName() != null && !currencyMaster.getCurrencyName().isEmpty()) {
			specs.add(CurrencyMasterSpecification.currencyNameSearch(currencyMaster.getCurrencyName()));
		}
		
		Specification<CurrencyMaster> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return currencyMasterRepo.findAll(combinedSpec);
	}

	public List<LoadOptionsStringDto> loadOptionsStringDTO() {
		return currencyMasterRepo.findAll().stream()
				.map(item -> new LoadOptionsStringDto(item.getCurrencyShortName(),item.getCurrencyShortName()))
				.collect(Collectors.toList());
	}
}
