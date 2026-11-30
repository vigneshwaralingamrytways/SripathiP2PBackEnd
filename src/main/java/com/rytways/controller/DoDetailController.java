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

import com.rytways.model.DoDetail;
import com.rytways.service.DoDetailService;

@RestController
@RequestMapping("/doDetail")
public class DoDetailController {

    @Autowired
    private DoDetailService doDetailService;

    @PostMapping("/create")
    public DoDetail create(@RequestBody DoDetail doDetail) {
        return doDetailService.create(doDetail);
    }

    @PutMapping("/update/{doDetailId}")
    public ResponseEntity<DoDetail> update(@PathVariable Long doDetailId, @RequestBody DoDetail doDetail) {
        DoDetail updated = doDetailService.update(doDetailId, doDetail);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/delete/{doDetailId}")
    public ResponseEntity<Void> delete(@PathVariable Long doDetailId) {
        if (!doDetailService.delete(doDetailId)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/getAll")
    public List<DoDetail> getAll() {
        return doDetailService.getAll();
    }
}