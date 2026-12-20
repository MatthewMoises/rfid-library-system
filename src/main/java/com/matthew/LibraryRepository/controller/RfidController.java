package com.matthew.LibraryRepository.controller;

import com.matthew.LibraryRepository.DTO.RfidScanRequest;
import com.matthew.LibraryRepository.DTO.RfidScanResponse;
import com.matthew.LibraryRepository.service.RfidService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/rfid")
public class RfidController {

    private final RfidService rfidService;
    private final String deviceKey;

    public RfidController(RfidService rfidService, @Value("${rfid.device-key}") String deviceKey) {
        this.rfidService = rfidService;
        this.deviceKey = deviceKey;
    }

    @PostMapping("/scan")
    public RfidScanResponse scan(@RequestHeader("X-Device-Key") String key,
                                 @RequestBody RfidScanRequest req) {
        if (!deviceKey.equals(key)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid device key");
        }
        return rfidService.scan(req.uid());
    }
}