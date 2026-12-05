package com.example.courier.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.courier.DAO.ParcelDAO;
import com.example.courier.Model.ParcelEntity;

/**
 * Business service layer for courier parcel management.
 */
@Service
public class ParcelService {

    private final ParcelDAO dao;

    public ParcelService(ParcelDAO dao) {
        this.dao = dao;
    }

    public ParcelEntity createParcel(ParcelEntity parcel) {
        return dao.saveParcel(parcel);
    }

    public List<ParcelEntity> getAllParcels() {
        return dao.getAllParcels();
    }

    public ParcelEntity getParcelById(Long id) {
        return dao.getParcelById(id);
    }

    public ParcelEntity updateParcel(Long id, ParcelEntity parcel) {
        return dao.updateParcel(id, parcel);
    }

    public void deleteParcel(Long id) {
        dao.deleteParcel(id);
    }

    public List<ParcelEntity> getParcelsByNumber(String parcelNumber) {
        return dao.findByParcelNumber(parcelNumber);
    }

    public List<ParcelEntity> getParcelsByStatus(String deliveryStatus) {
        return dao.findByDeliveryStatus(deliveryStatus);
    }
}
