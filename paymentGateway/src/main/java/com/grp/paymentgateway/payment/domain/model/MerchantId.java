package com.grp.paymentgateway.payment.domain.model;

import java.util.Objects;
import java.util.UUID;

public record MerchantId(UUID value) {

    public MerchantId {
        Objects.requireNonNull(value, "Merchant ID must not be null");
    }

    public static MerchantId of(UUID value) {
        return new MerchantId(value);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
