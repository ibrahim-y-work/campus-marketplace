package com.campusmarketplace.marketplace.dto;

import com.campusmarketplace.marketplace.entity.Item;
import java.time.LocalDateTime;
import java.util.UUID;

public record ItemResponse(
        UUID id,
        String name,
        String description,
        String category,
        String condition,
        String status,
        UUID ownerId,
        String ownerName,
        LocalDateTime createdAt
) {
    public static ItemResponse fromEntity(Item item) {
        return new ItemResponse(
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getCategory().name(),
                item.getCondition().name(),
                item.getItemStatus().name(),
                item.getOwner().getId(),
                item.getOwner().getFirstName() + " " + item.getOwner().getLastName(),
                item.getCreatedAt()
        );
    }
}