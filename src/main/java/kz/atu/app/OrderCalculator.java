package kz.atu.app;

public class OrderCalculator {

    public double calculateTotal(double price, int quantity, String promoCode) {
        if (price < 0 || quantity <= 0) {
            throw new IllegalArgumentException("Цена и количество должны быть положительными");
        }
        double subtotal = price * quantity;
        double discount = 0.0;

        if ("ATU10".equalsIgnoreCase(promoCode)) {
            discount = 0.10;
        } else if ("VIP20".equalsIgnoreCase(promoCode) && subtotal >= 1000) {
            discount = 0.20;
        }

        return Math.round(subtotal * (1.0 - discount) * 100.0) / 100.0;
    }

    public boolean isEligibleForFreeShipping(double totalAmount) {
        return totalAmount >= 500.0;
    }
}
