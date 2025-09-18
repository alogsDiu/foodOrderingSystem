package com.progect.payment.food_order_payment.services;

import org.springframework.stereotype.Service;

@Service
public class PaymentCreationService {
    public String getCreatedUrl(double totalAmount){
        return "pay_"+totalAmount+"_dollars";
    }
}
