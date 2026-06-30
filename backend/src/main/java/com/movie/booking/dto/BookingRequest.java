package com.movie.booking.dto;

import java.util.List;

public class BookingRequest {
    private Long showId;
    private List<String> seatNumbers;
    private String paymentMethod;
    private String cardNumber;

    public BookingRequest() {}

    public BookingRequest(Long showId, List<String> seatNumbers, String paymentMethod, String cardNumber) {
        this.showId = showId;
        this.seatNumbers = seatNumbers;
        this.paymentMethod = paymentMethod;
        this.cardNumber = cardNumber;
    }

    public Long getShowId() { return showId; }
    public void setShowId(Long showId) { this.showId = showId; }

    public List<String> getSeatNumbers() { return seatNumbers; }
    public void setSeatNumbers(List<String> seatNumbers) { this.seatNumbers = seatNumbers; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
}
