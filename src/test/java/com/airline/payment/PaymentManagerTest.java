package com.airline.payment;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PaymentManagerTest {
    private PaymentManager manager;

    @BeforeEach
    void setUp() {
        manager = new PaymentManager();
    }

    @Test
    void processesSuccessfulPaymentAndRecordsIt() {
        Payment payment = new Payment("PAY-1", 250.0);
        PaymentMethod method = amount -> true;

        assertTrue(manager.processPayment(payment, method));
        assertEquals(PaymentStatus.SUCCESSFUL, payment.getPaymentStatus());
        assertSame(method, payment.getPaymentMethod());
        assertSame(payment, manager.findPayment("PAY-1"));
    }

    @Test
    void declinedOrThrowingMethodForPaymentFailAndRecordsAttempt() {
        Payment declined = new Payment("PAY-DECLINED", 100);
        Payment throwing = new Payment("PAY-ERROR", 100);

        assertFalse(manager.processPayment(declined, amount -> false));
        assertFalse(manager.processPayment(throwing, amount -> {
            throw new IllegalArgumentException("declined");
        }));
        assertEquals(PaymentStatus.FAILED, declined.getPaymentStatus());
        assertEquals(PaymentStatus.FAILED, throwing.getPaymentStatus());
        assertSame(declined, manager.findPayment("PAY-DECLINED"));
        assertSame(throwing, manager.findPayment("PAY-ERROR"));
    }

    @Test
    void rejectsNullPaymentOrMethodAndDuplicateIds() {
        assertThrows(IllegalArgumentException.class, () -> manager.processPayment(null, amount -> true));
        assertThrows(IllegalArgumentException.class,
                () -> manager.processPayment(new Payment("PAY-1", 10), null));
        manager.processPayment(new Payment("PAY-1", 10), amount -> true);
        assertThrows(IllegalArgumentException.class,
                () -> manager.processPayment(new Payment("PAY-1", 20), amount -> true));
    }

    @Test
    void refundsSuccessfulPaymentAndRejectsRepeatRefund() {
        Payment payment = new Payment("PAY-REFUND", 100);
        PaymentMethod method = refundable(true);
        manager.processPayment(payment, method);

        assertTrue(manager.processRefund(payment.getPaymentId()));
        assertEquals(PaymentStatus.REFUNDED, payment.getPaymentStatus());
        assertFalse(manager.processRefund(payment.getPaymentId()));
    }

    @Test
    void refusesRefundWhenPaymentIsMissingOrFailedOrMethodIsNotRefundable() {
        assertFalse(manager.processRefund("missing"));

        Payment failed = new Payment("PAY-FAILED", 10);
        manager.processPayment(failed, amount -> false);
        assertFalse(manager.processRefund(failed.getPaymentId()));

        Payment nonRefundable = new Payment("PAY-NONREFUND", 10);
        manager.processPayment(nonRefundable, amount -> true);
        assertFalse(manager.processRefund(nonRefundable.getPaymentId()));
        assertEquals(PaymentStatus.SUCCESSFUL, nonRefundable.getPaymentStatus());
    }

    @Test
    void failedRefundLeavesPaymentSuccessful() {
        Payment payment = new Payment("PAY-REFUND-FAIL", 10);
        manager.processPayment(payment, refundable(false));

        assertFalse(manager.processRefund(payment.getPaymentId()));
        assertEquals(PaymentStatus.SUCCESSFUL, payment.getPaymentStatus());
    }

    @Test
    void cancellingPendingPaymentMarkFailAndCannotCancelAgain() {
        Payment payment = new Payment("PAY-CANCEL", 10);
        manager.processPayment(payment, amount -> false);
        Payment pending = new Payment("PAY-PENDING", 10);
        assertEquals(PaymentStatus.FAILED, payment.getPaymentStatus());
        assertEquals(PaymentStatus.PENDING, pending.getPaymentStatus());
        pending.cancelPayment();
        assertEquals(PaymentStatus.FAILED, pending.getPaymentStatus());
        assertThrows(IllegalStateException.class, pending::cancelPayment);
    }

    @Test
    void cancelPaymentReportsMissingAndSuccessfulTransactions() {
        assertThrows(IllegalArgumentException.class, () -> manager.cancelPayment("missing"));
        Payment payment = new Payment("PAY-SUCCESS", 10);
        manager.processPayment(payment, amount -> true);
        assertThrows(IllegalStateException.class, () -> manager.cancelPayment(payment.getPaymentId()));
    }

    @Test
    void allPaymentsSnapshotIsImmutable() {
        manager.processPayment(new Payment("PAY-1", 10), amount -> true);

        assertEquals(1, manager.getAllPayments().size());
        assertThrows(UnsupportedOperationException.class, () -> manager.getAllPayments().clear());
        assertNull(manager.findPayment("missing"));
    }

    @Test
    void creditCardAndWalletMethodsValidateAmountsAndMaskCredentials() {
        CreditCardPayment card = new CreditCardPayment("1234567812349876", "Card Holder");
        assertTrue(card.pay(1));
        assertEquals("**** **** **** 9876", card.getMaskedCardNumber());
        assertThrows(IllegalArgumentException.class, () -> card.pay(0));
        assertThrows(IllegalArgumentException.class,
                () -> new CreditCardPayment("1234", "Holder").pay(1));

        DigitalWalletPayment wallet = new DigitalWalletPayment("Wallet", "account-1234");
        assertTrue(wallet.pay(5000));
        assertEquals("****1234", wallet.getMaskedWalletAccount());
        assertThrows(IllegalArgumentException.class, () -> wallet.pay(5000.01));
        assertThrows(IllegalArgumentException.class, () -> wallet.refund(0));
    }

    @Test
    void creditCardRequiresNumericNumberAndTextCardholderName() {
        assertThrows(IllegalArgumentException.class,
                () -> new CreditCardPayment("123456781234ABCD", "Card Holder").pay(1));
        assertThrows(IllegalArgumentException.class,
                () -> new CreditCardPayment("1234567812345678", "123456").pay(1));
        assertTrue(new CreditCardPayment("1234-5678-1234-5678", "Anne-Marie O'Neil").pay(1));
    }

    private static PaymentMethod refundable(boolean result) {
        return new RefundablePaymentMethod() {
            @Override
            public boolean pay(double amount) {
                return true;
            }

            @Override
            public boolean refund(double amount) {
                return result;
            }
        };
    }

    private interface RefundablePaymentMethod extends PaymentMethod, Refundable {}
}
