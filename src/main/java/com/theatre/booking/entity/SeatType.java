package com.theatre.booking.entity;

import java.math.BigDecimal;

public enum SeatType {
    BASE(200), SILVER(300), GOLD(500), ELITE(700);

    private final BigDecimal price;
    SeatType(int price) { this.price = BigDecimal.valueOf(price).setScale(2); }
    public BigDecimal getPrice() { return price; }
}
