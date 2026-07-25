package task4_hotelreservation;

import java.util.UUID;

public class PaymentProcessor {
    public static class PaymentResult {
        private boolean success;
        private String transactionId;
        private String message;

        public PaymentResult(boolean success, String transactionId, String message) {
            this.success = success;
            this.transactionId = transactionId;
            this.message = message;
        }

        public boolean isSuccess() { return success; }
        public String getTransactionId() { return transactionId; }
        public String getMessage() { return message; }
    }

    public PaymentResult processCardPayment(String cardHolder, String cardNumber, String expiry, String cvv, double amount) {
        if (cardNumber == null || cardNumber.replaceAll("\\s+", "").length() < 13) {
            return new PaymentResult(false, null, "Invalid Credit/Debit card number format.");
        }
        if (cvv == null || cvv.length() < 3) {
            return new PaymentResult(false, null, "Invalid CVV security code.");
        }

        String txId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new PaymentResult(true, txId, "Payment of $" + String.format("%.2f", amount) + " authorized successfully.");
    }

    public PaymentResult processUpiPayment(String upiId, double amount) {
        if (upiId == null || !upiId.contains("@")) {
            return new PaymentResult(false, null, "Invalid UPI ID (must contain @).");
        }

        String txId = "UPI-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new PaymentResult(true, txId, "UPI Payment of $" + String.format("%.2f", amount) + " received successfully.");
    }
}
