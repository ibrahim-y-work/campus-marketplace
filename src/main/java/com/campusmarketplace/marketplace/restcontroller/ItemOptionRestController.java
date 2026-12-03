package com.campusmarketplace.marketplace.restcontroller;

import com.campusmarketplace.marketplace.dto.ItemOptionRegistrationRequest;
import com.campusmarketplace.marketplace.dto.ItemOptionResponse;
import com.campusmarketplace.marketplace.service.ItemOptionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("api/v1/item-options")
public class ItemOptionRestController {
    private final ItemOptionService itemOptionService;

    @Autowired
    public ItemOptionRestController(ItemOptionService itemOptionService) {
        this.itemOptionService = itemOptionService;
    }

    // add
    @PostMapping
    public ResponseEntity<ItemOptionResponse> addItemOption(@Valid @RequestBody ItemOptionRegistrationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(itemOptionService.addItemOption(request));
    }

    // update
    @PutMapping("/{id}")
    public ResponseEntity<ItemOptionResponse> updateItemOption(@PathVariable UUID id, @Valid @RequestBody ItemOptionRegistrationRequest request) {
        return ResponseEntity.ok(itemOptionService.updateItemOption(id, request));
    }

    // delete
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItemOption(@PathVariable UUID id) {
        itemOptionService.deleteItemOptionById(id);
        return ResponseEntity.noContent().build();
    }

    // read
    @GetMapping("/{id}")
    public ResponseEntity<ItemOptionResponse> getItemOption(@PathVariable UUID id) {
        return ResponseEntity.ok(itemOptionService.getItemOptionById(id));
    }
}
