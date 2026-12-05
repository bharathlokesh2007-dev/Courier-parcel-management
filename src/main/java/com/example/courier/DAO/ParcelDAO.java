package com.example.courier.DAO;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.example.courier.Model.ParcelEntity;
import com.example.courier.Repository.ParcelRepository;

/**
 * Data access object encapsulating persistence operations for courier parcels.
 */
@Component
public class ParcelDAO {

    private final ParcelRepository repository;

    public ParcelDAO(ParcelRepository repository) {
        this.repository = repository;
    }

    public ParcelEntity saveParcel(ParcelEntity parcel) {
        if (repository.existsByParcelNumber(parcel.getParcelNumber())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Parcel number already exists: " + parcel.getParcelNumber());
        }
        return repository.save(parcel);
    }

    public List<ParcelEntity> getAllParcels() {
        return repository.findAll();
    }

    public ParcelEntity getParcelById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Parcel not found with ID: " + id));
    }

    public ParcelEntity updateParcel(Long id, ParcelEntity parcel) {
        ParcelEntity existing = getParcelById(id);
        if (repository.existsByParcelNumberAndParcelIdNot(parcel.getParcelNumber(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Parcel number already exists: " + parcel.getParcelNumber());
        }
        existing.setParcelNumber(parcel.getParcelNumber());
        existing.setSenderName(parcel.getSenderName());
        existing.setReceiverName(parcel.getReceiverName());
        existing.setParcelWeight(parcel.getParcelWeight());
        existing.setParcelType(parcel.getParcelType());
        existing.setDeliveryAddress(parcel.getDeliveryAddress());
        existing.setDeliveryStatus(parcel.getDeliveryStatus());
        existing.setBookingDate(parcel.getBookingDate());
        return repository.save(existing);
    }

    public void deleteParcel(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Parcel not found with ID: " + id);
        }
        repository.deleteById(id);
    }

    public List<ParcelEntity> findByParcelNumber(String parcelNumber) {
        return repository.findByParcelNumber(parcelNumber);
    }

    public List<ParcelEntity> findByDeliveryStatus(String deliveryStatus) {
        return repository.findByDeliveryStatus(deliveryStatus);
    }
}
