package com.courier.service;

import com.courier.exception.InvalidInputException;
import com.courier.model.Courier;

import java.util.List;

public interface CourierOperations {

    void registerCourier(Courier courier) throws InvalidInputException;

    void updateStatus(String trackingId, String newStatus) throws InvalidInputException;

    void deleteCourier(String trackingId) throws InvalidInputException;

    Courier trackCourier(String trackingId) throws InvalidInputException;

    List<Courier> getAllCouriers();

    List<Courier> getCouriersByOwner(String username);
}
