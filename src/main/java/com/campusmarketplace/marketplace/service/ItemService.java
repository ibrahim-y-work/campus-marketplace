package com.campusmarketplace.marketplace.service;

import com.campusmarketplace.marketplace.dto.ItemRegistrationRequest;
import com.campusmarketplace.marketplace.dto.ItemResponse;
import com.campusmarketplace.marketplace.entity.Item;
import com.campusmarketplace.marketplace.entity.User;
import com.campusmarketplace.marketplace.exception.BusinessRuleException;
import com.campusmarketplace.marketplace.exception.ResourceNotFoundException;
import com.campusmarketplace.marketplace.repository.ItemRepository;
import com.campusmarketplace.marketplace.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ItemService {
    static final int MAX_PAGE_SIZE = 50;
    static final List<String> SORTABLE_FIELDS =
            List.of("createdAt", "updatedAt", "name", "category", "condition", "itemStatus");

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    @Autowired
    public ItemService(ItemRepository itemrepository, UserRepository userRepository) {
        this.itemRepository = itemrepository;
        this.userRepository = userRepository;
    }

    private Item convertDTOToItem(ItemRegistrationRequest item) {
        User owner = userRepository.findById(item.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("The owner doesn't exist"));

        Item newItem = new Item();

        newItem.setName(item.getName());
        newItem.setDescription(item.getDescription());
        newItem.setCategory(item.getCategory());
        newItem.setCondition(item.getCondition());
        newItem.setItemStatus(item.getStatus());
        newItem.setOwner(owner);

        return newItem;
    }

    private Item findItemOrThrow(UUID id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item doesn't exist"));
    }

    @Transactional
    public ItemResponse addItem(ItemRegistrationRequest request) {
        Item savedItem = itemRepository.save(convertDTOToItem(request));
        return ItemResponse.fromEntity(savedItem);
    }

    @Transactional
    public void deleteItemById(UUID id) {
        if (!itemRepository.existsById(id)) {
            throw new ResourceNotFoundException("Item doesn't exist");
        }
        itemRepository.deleteById(id);
    }

    @Transactional
    public ItemResponse updateItem(UUID id, ItemRegistrationRequest request) {
        Item item = findItemOrThrow(id);

        if (!request.getOwnerId().equals(item.getOwner().getId())) {
            throw new BusinessRuleException("Changing the item owner is not allowed");
        }

        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setItemStatus(request.getStatus());
        item.setCondition(request.getCondition());
        item.setCategory(request.getCategory());

        return ItemResponse.fromEntity(item);
    }

    @Transactional(readOnly = true)
    public ItemResponse getItemById(UUID id) {
        return ItemResponse.fromEntity(findItemOrThrow(id));
    }

    @Transactional(readOnly = true)
    public Page<ItemResponse> getAllItems(int pageNum, int pageSize, String sortBy, String sortDir) {
        if (!SORTABLE_FIELDS.contains(sortBy)) {
            throw new BusinessRuleException("Cannot sort by '" + sortBy + "'. Allowed fields: " + SORTABLE_FIELDS);
        }

        Sort.Direction direction = "ASC".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        int safePage = Math.max(pageNum, 0);
        int safeSize = Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE);

        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(direction, sortBy));

        return itemRepository.findAll(pageable).map(ItemResponse::fromEntity);
    }
}
