package com.rytways.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping; 
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.PurposeOfUse;
import com.rytways.service.PurposeOfUseService;

@RestController
@RequestMapping("/purposeOfUse")
public class PurposeOfUseController {

    @Autowired
    private PurposeOfUseService purposeOfUseService;

    @PostMapping("/loadOptions")
    public ResponseEntity<List<PurposeOfUse>> loadOptions( ) {
        List<PurposeOfUse> list = purposeOfUseService.getAllPurposeOfUse();
        return new ResponseEntity<>(list, HttpStatus.OK);
    }
}