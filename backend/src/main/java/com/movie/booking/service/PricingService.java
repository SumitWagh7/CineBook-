package com.movie.booking.service;

import com.movie.booking.entity.Show;

public interface PricingService {
    double calculateDynamicPrice(Show show);
}
