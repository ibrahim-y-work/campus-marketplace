package com.campusmarketplace.marketplace.repository;

import com.campusmarketplace.marketplace.entity.ItemOption;
import com.campusmarketplace.marketplace.enums.OptionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ItemOptionRepository extends JpaRepository<ItemOption, UUID> {
    boolean existsByItem_IdAndOptionType(UUID itemId, OptionType optionType);
}
