package com.campusmarketplace.marketplace.dto;

import com.campusmarketplace.marketplace.entity.ItemOption;
import java.math.BigDecimal; // لو بتستخدم BigDecimal للسعر
import java.util.UUID;

public record ItemOptionResponse(
        UUID id,
        UUID itemId,
        String optionType,
        BigDecimal price,
        String status
) {
    public static ItemOptionResponse fromEntity(ItemOption option) {
        return new ItemOptionResponse(
                option.getId(),
                option.getItem().getId(),
                option.getOptionType().name(),
                option.getPrice(),
                option.getItemOptionStatus().name()
        );
    }
}