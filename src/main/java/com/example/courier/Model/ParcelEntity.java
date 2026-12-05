package com.example.courier.Model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * JPA entity representing a courier parcel booking and delivery record.
 */
@Entity
@Table(name = "parcel")
public class ParcelEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "parcel_id")
    private Long parcelId;

    @NotBlank(message = "Parcel number is required")
    @Column(name = "parcel_number", length = 50, nullable = false, unique = true)
    private String parcelNumber;

    @NotBlank(message = "Sender name is required")
    @Column(name = "sender_name", length = 100, nullable = false)
    private String senderName;

    @NotBlank(message = "Receiver name is required")
    @Column(name = "receiver_name", length = 100, nullable = false)
    private String receiverName;

    @NotNull(message = "Parcel weight is required")
    @DecimalMin(value = "0.01", message = "Parcel weight must be greater than 0")
    @Column(name = "parcel_weight", nullable = false)
    private Double parcelWeight;

    @NotBlank(message = "Parcel type is required")
    @Column(name = "parcel_type", length = 40, nullable = false)
    private String parcelType;

    @NotBlank(message = "Delivery address is required")
    @Column(name = "delivery_address", length = 255, nullable = false)
    private String deliveryAddress;

    @NotBlank(message = "Delivery status is required")
    @Column(name = "delivery_status", length = 40, nullable = false)
    private String deliveryStatus;

    @NotNull(message = "Booking date is required")
    @Column(name = "booking_date", nullable = false)
    private LocalDate bookingDate;

    public Long getParcelId() {
        return parcelId;
    }

    public void setParcelId(Long parcelId) {
        this.parcelId = parcelId;
    }

    public String getParcelNumber() {
        return parcelNumber;
    }

    public void setParcelNumber(String parcelNumber) {
        this.parcelNumber = parcelNumber;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public Double getParcelWeight() {
        return parcelWeight;
    }

    public void setParcelWeight(Double parcelWeight) {
        this.parcelWeight = parcelWeight;
    }

    public String getParcelType() {
        return parcelType;
    }

    public void setParcelType(String parcelType) {
        this.parcelType = parcelType;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(String deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }
}
