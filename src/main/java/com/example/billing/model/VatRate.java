package com.example.billing.model;

public enum VatRate {
    VAT_0(0.0),
    VAT_5_5(5.5),
    VAT_10(10.0),
    VAT_20(20.0);

    private final double rate;

    VatRate(double rate) {
        this.rate = rate;
    }

    public double getRate() {
        return rate;
    }
}
