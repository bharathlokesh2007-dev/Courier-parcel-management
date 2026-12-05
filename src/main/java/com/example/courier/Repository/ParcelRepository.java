package com.example.courier.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.courier.Model.ParcelEntity;

/**
 * Spring Data JPA repository for courier parcel records.
 */
public interface ParcelRepository extends JpaRepository<ParcelEntity, Long> {

    boolean existsByParcelNumber(String parcelNumber);

    boolean existsByParcelNumberAndParcelIdNot(String parcelNumber, Long parcelId);

    @Query("select p from ParcelEntity p where lower(p.parcelNumber) = lower(:parcelNumber)")
    List<ParcelEntity> findByParcelNumber(@Param("parcelNumber") String parcelNumber);

    @Query("select p from ParcelEntity p where lower(p.deliveryStatus) = lower(:deliveryStatus)")
    List<ParcelEntity> findByDeliveryStatus(@Param("deliveryStatus") String deliveryStatus);
}
