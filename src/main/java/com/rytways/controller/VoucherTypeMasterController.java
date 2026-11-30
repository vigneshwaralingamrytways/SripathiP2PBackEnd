package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.VoucherTypeMaster;
import com.rytways.service.VoucherTypeMasterService;

@RestController
@RequestMapping("/voucherTypeMaster")
public class VoucherTypeMasterController {
	@Autowired
	VoucherTypeMasterService VoucherTypeMasterService;

	@GetMapping("/getAll")
	public List<VoucherTypeMaster> getAll() {
		return VoucherTypeMasterService.getAll();
	}

	@PostMapping("/create")
	public VoucherTypeMaster createVoucher(@RequestBody VoucherTypeMaster voucherTypeMaster) {
		return VoucherTypeMasterService.createVoucer(voucherTypeMaster);
	}

	@DeleteMapping("/delete/{id}")
	public String deleteVoucher(@PathVariable Long id) {
		return VoucherTypeMasterService.deleete(id);
	}

	@GetMapping("/getByUnit/{unit}")
	public List<VoucherTypeMaster> getByUnit(@PathVariable String unit) {
		return VoucherTypeMasterService.findbYUnit(unit);
	}

	@PostMapping("/update")
	public VoucherTypeMaster updateVoiucher(@RequestBody VoucherTypeMaster voucherTypeMaster) {
		return VoucherTypeMasterService.update(voucherTypeMaster);
	}

}
