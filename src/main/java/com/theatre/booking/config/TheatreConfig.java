package com.theatre.booking.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class TheatreConfig {
    @Value("${theatre.seats-per-show}")
    private int seatsPerShow;
    @Value("${theatre.audis}")
    private int audis;
    @Value("${theatre.show-times}")
    private List<String> showTimes;

    public int getSeatsPerShow() { return seatsPerShow; }
    public int getAudis() { return audis; }
    public List<String> getShowTimes() { return showTimes; }
}
