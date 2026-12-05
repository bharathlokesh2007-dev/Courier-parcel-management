package com.example.courier.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.courier.Model.ParcelEntity;
import com.example.courier.Service.ParcelService;

import jakarta.validation.Valid;

/**
 * REST controller exposing CRUD and tracking endpoints for courier parcels.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ParcelController {

    private final ParcelService service;

    public ParcelController(ParcelService service) {
        this.service = service;
    }

    @PostMapping("/parcels")
    public ResponseEntity<ParcelEntity> createParcel(@Valid @RequestBody ParcelEntity parcel) {
        ParcelEntity saved = service.createParcel(parcel);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/parcels")
    public List<ParcelEntity> getAllParcels() {
        return service.getAllParcels();
    }

    @GetMapping("/parcels/{id}")
    public ParcelEntity getParcelById(@PathVariable Long id) {
        return service.getParcelById(id);
    }

    @PutMapping("/parcels/{id}")
    public ParcelEntity updateParcel(
            @PathVariable Long id,
            @Valid @RequestBody ParcelEntity parcel) {
        return service.updateParcel(id, parcel);
    }

    @DeleteMapping("/parcels/{id}")
    public ResponseEntity<String> deleteParcel(@PathVariable Long id) {
        service.deleteParcel(id);
        return ResponseEntity.ok("Parcel deleted successfully");
    }

    @GetMapping("/parcels/number/{parcelNumber}")
    public List<ParcelEntity> getParcelsByNumber(@PathVariable String parcelNumber) {
        return service.getParcelsByNumber(parcelNumber);
    }

    @GetMapping("/parcels/status/{deliveryStatus}")
    public List<ParcelEntity> getParcelsByStatus(@PathVariable String deliveryStatus) {
        return service.getParcelsByStatus(deliveryStatus);
    }
}
