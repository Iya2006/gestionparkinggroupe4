package com.parking.dao.interfaces;

import com.parking.model.Payment;

public interface PaymentDAO extends GenericDAO<Payment, Integer> {
    boolean recordPayment(Payment payment);
}