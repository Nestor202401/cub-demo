package com.cub.application.controller;

import com.cub.application.dto.CoindeskRawResponseDto;
import com.cub.application.dto.TransformedCoindeskResponseDto;
import com.cub.application.service.CoindeskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/coindesk")
public class CoindeskController {

    private final CoindeskService coindeskService;

    @Autowired
    public CoindeskController(CoindeskService coindeskService) {
        this.coindeskService = coindeskService;
    }

    @GetMapping("/raw")
    public ResponseEntity<CoindeskRawResponseDto> getRawCoindeskData() {
        return ResponseEntity.ok(coindeskService.fetchRawCoindeskData());
    }

    @GetMapping("/transformed")
    public ResponseEntity<TransformedCoindeskResponseDto> getTransformedCoindeskData() {
        return ResponseEntity.ok(coindeskService.getTransformedData());
    }
}
