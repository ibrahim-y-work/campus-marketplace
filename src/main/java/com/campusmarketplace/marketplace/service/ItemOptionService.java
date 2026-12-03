package com.campusmarketplace.marketplace.service;

import com.campusmarketplace.marketplace.dto.ItemOptionRegistrationRequest;
import com.campusmarketplace.marketplace.dto.ItemOptionResponse;
import com.campusmarketplace.marketplace.entity.Item;
import com.campusmarketplace.marketplace.entity.ItemOption;
import com.campusmarketplace.marketplace.enums.OptionType;
import com.campusmarketplace.marketplace.exception.BusinessRuleException;
import com.campusmarketplace.marketplace.exception.DuplicateResourceException;
import com.campusmarketplace.marketplace.exception.ResourceNotFoundException;
import com.campusmarketplace.marketplace.repository.ItemOptionRepository;
import com.campusmarketplace.marketplace.repository.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class ItemOptionService {
    private final ItemOptionRepository optionRepository;
    private final ItemRepository itemRepository;

    @Autowired
    public ItemOptionService(ItemOptionRepository optionRepository, ItemRepository itemRepository) {
        this.optionRepository = optionRepository;
        this.itemRepository = itemRepository;
    }

    private ItemOption convertDTOToItemOption(ItemOptionRegistrationRequest request) {
        Item item = itemRepository.findById(request.getItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Item of the Item Option doesn't exist"));
        ItemOption option = new ItemOption();

        option.setItem(item);
        option.setPrice(request.getPrice());
        option.setItemOptionStatus(request.getStatus());
        option.setOptionType(request.getOptionType());

        return option;
    }

    private ItemOption findOptionOrThrow(UUID id) {
        return optionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item Option doesn't exist"));
    }

    // A SELL option needs a price; BORROW and EXCHANGE options can be free.
    private void validatePrice(OptionType optionType, BigDecimal price) {
        if (optionType == OptionType.SELL && price == null) {
            throw new BusinessRuleException("Price is required for SELL options");
        }
    }

    private DuplicateResourceException duplicateOption(OptionType optionType) {
        return new DuplicateResourceException("This item already has a " + optionType + " option");
    }

    @Transactional
    public ItemOptionResponse addItemOption(ItemOptionRegistrationRequest request) {
        validatePrice(request.getOptionType(), request.getPrice());

        ItemOption option = convertDTOToItemOption(request);

        if (optionRepository.existsByItem_IdAndOptionType(request.getItemId(), request.getOptionType())) {
            throw duplicateOption(request.getOptionType());
        }

        return ItemOptionResponse.fromEntity(optionRepository.save(option));
    }

    @Transactional
    public void deleteItemOptionById(UUID id) {
        if (!optionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Item Option doesn't exist");
        }

        optionRepository.deleteById(id);
    }

    @Transactional
    public ItemOptionResponse updateItemOption(UUID id, ItemOptionRegistrationRequest request) {
        ItemOption itemOption = findOptionOrThrow(id);

        if (!request.getItemId().equals(itemOption.getItem().getId())) {
            throw new BusinessRuleException("Changing the parent item of an option is not allowed");
        }

        validatePrice(request.getOptionType(), request.getPrice());

        boolean typeChanged = request.getOptionType() != itemOption.getOptionType();
        if (typeChanged && optionRepository.existsByItem_IdAndOptionType(request.getItemId(), request.getOptionType())) {
            throw duplicateOption(request.getOptionType());
        }

        itemOption.setItemOptionStatus(request.getStatus());
        itemOption.setOptionType(request.getOptionType());
        itemOption.setPrice(request.getPrice());

        return ItemOptionResponse.fromEntity(itemOption);
    }

    @Transactional(readOnly = true)
    public ItemOptionResponse getItemOptionById(UUID id) {
        return ItemOptionResponse.fromEntity(findOptionOrThrow(id));
    }
}
