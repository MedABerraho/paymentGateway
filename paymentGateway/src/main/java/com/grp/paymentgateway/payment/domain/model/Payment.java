package com.grp.paymentgateway.payment.domain.model;

import com.grp.paymentgateway.payment.domain.exception.InvalidPaymentStateException;

import java.time.Instant;
import java.util.Objects;

public class Payment {

    private final PaymentId id;
    private final MerchantId merchantId;
    private final Money money;
    private final PaymentMethod paymentMethod;
    private final PaymentProvider provider;

    private PaymentStatus status;

    private final Instant createdAt;
    private Instant updatedAt;

    private Payment(
            PaymentId id,
            MerchantId merchantId,
            Money money,
            PaymentMethod paymentMethod,
            PaymentProvider provider
    ) {

        this.id = Objects.requireNonNull(id);
        this.merchantId = Objects.requireNonNull(merchantId);
        this.money = Objects.requireNonNull(money);
        this.paymentMethod = Objects.requireNonNull(paymentMethod);
        this.provider = Objects.requireNonNull(provider);

        this.status = PaymentStatus.CREATED;

        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public static Payment create(
            MerchantId merchantId,
            Money money,
            PaymentMethod paymentMethod,
            PaymentProvider provider
    ) {

        return new Payment(
                PaymentId.generate(),
                merchantId,
                money,
                paymentMethod,
                provider
        );
    }

    public void authorize() {
        requireStatus(PaymentStatus.CREATED);

        status = PaymentStatus.AUTHORIZED;
        touch();
    }

    public void capture() {
        requireStatus(PaymentStatus.AUTHORIZED);

        status = PaymentStatus.CAPTURED;
        touch();
    }

    public void refund() {
        requireStatus(PaymentStatus.CAPTURED);

        status = PaymentStatus.REFUNDED;
        touch();
    }

    public void cancel() {
        requireStatus(PaymentStatus.CREATED);

        status = PaymentStatus.CANCELLED;
        touch();
    }

    public void fail() {

        if (status != PaymentStatus.CREATED &&
                status != PaymentStatus.AUTHORIZED) {

            throw new InvalidPaymentStateException(
                    "Payment cannot fail when status is " + status
            );
        }

        status = PaymentStatus.FAILED;
        touch();
    }

    private void requireStatus(PaymentStatus expected) {

        if (status != expected) {
            throw new InvalidPaymentStateException(
                    String.format(
                            "Invalid payment state. Expected %s but was %s.",
                            expected,
                            status
                    )
            );
        }
    }

    private void touch() {
        updatedAt = Instant.now();
    }

    public PaymentId getId() {
        return id;
    }

    public MerchantId getMerchantId() {
        return merchantId;
    }

    public Money getMoney() {
        return money;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public PaymentProvider getProvider() {
        return provider;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

}
