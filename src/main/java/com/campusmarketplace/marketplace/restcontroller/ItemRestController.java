package com.campusmarketplace.marketplace.restcontroller;

import com.campusmarketplace.marketplace.dto.ItemRegistrationRequest;
import com.campusmarketplace.marketplace.dto.ItemResponse;
import com.campusmarketplace.marketplace.entity.Item;
import com.campusmarketplace.marketplace.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import static com.campusmarketplace.marketplace.dto.ItemResponse.fromEntity;

@RestController
@RequestMapping("/api/v1/items")
public class ItemRestController {
    private final ItemService itemService;

    @Autowired
    public ItemRestController(ItemService itemService) {
        this.itemService = itemService;
    }


    // add
    @PostMapping
    public ResponseEntity<ItemResponse> addItem(@Valid @RequestBody ItemRegistrationRequest request){
        Item theItem=itemService.addItem(request);
        ItemResponse theItemResponse=fromEntity(theItem);
        return ResponseEntity.status(HttpStatus.CREATED).body(theItemResponse);
    }

    // update
    @PutMapping("/{id}")
    public ResponseEntity<ItemResponse> updateItem(@PathVariable UUID id, @Valid @RequestBody ItemRegistrationRequest request){
        Item theItem=itemService.updateItem(id,request);
        ItemResponse theItemResponse=fromEntity(theItem);
        return ResponseEntity.status(HttpStatus.OK).body(theItemResponse);
    }

    // delete
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable UUID id){
        itemService.deleteItemById(id);
        return ResponseEntity.noContent().build();
    }
    // read
    @GetMapping("/{id}")
    public ResponseEntity<ItemResponse> getItem(@PathVariable UUID id){
        Item theItem=itemService.getItemById(id);
        ItemResponse theItemResponse=fromEntity(theItem);
        return ResponseEntity.status(HttpStatus.OK).body(theItemResponse);
    }

    @GetMapping
    public ResponseEntity<Page<ItemResponse>> getAllItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir
    ) {
        Page<ItemResponse> items = itemService.getAllItems(page, sortBy, sortDir,size);
        return ResponseEntity.ok(items);
    }

}
