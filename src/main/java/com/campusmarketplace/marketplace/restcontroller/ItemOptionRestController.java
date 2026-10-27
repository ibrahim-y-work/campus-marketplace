package com.campusmarketplace.marketplace.restcontroller;

import com.campusmarketplace.marketplace.dto.ItemOptionRegistrationRequest;
import com.campusmarketplace.marketplace.dto.ItemOptionResponse;
import com.campusmarketplace.marketplace.entity.ItemOption;
import com.campusmarketplace.marketplace.service.ItemOptionService;
import com.campusmarketplace.marketplace.service.ItemService;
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
    public ResponseEntity<ItemOptionResponse> addItemOption(@Valid @RequestBody ItemOptionRegistrationRequest request){
        ItemOption theItemOption=itemOptionService.addItemOption(request);
        ItemOptionResponse itemOptionResponse=ItemOptionResponse.fromEntity(theItemOption);
        return ResponseEntity.status(HttpStatus.CREATED).body(itemOptionResponse);
    }

    // update
    @PutMapping("/{id}")
    public ResponseEntity<ItemOptionResponse> updateItemOption(@PathVariable UUID id, @Valid @RequestBody ItemOptionRegistrationRequest request){
        ItemOption theItemOption=itemOptionService.updateItemOption(id,request);
        ItemOptionResponse itemOptionResponse=ItemOptionResponse.fromEntity(theItemOption);
        return ResponseEntity.status(HttpStatus.OK).body(itemOptionResponse);
    }

    // delete
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItemOption(@PathVariable UUID id){
        itemOptionService.deleteItemOptionById(id);
        return ResponseEntity.noContent().build();
    }
    // read
    @GetMapping("/{id}")
    public ResponseEntity<ItemOptionResponse> getItemOption(@PathVariable UUID id){
        ItemOption theItemOption=itemOptionService.getItemOptionById(id);
        ItemOptionResponse itemOptionResponse=ItemOptionResponse.fromEntity(theItemOption);
        return ResponseEntity.status(HttpStatus.OK).body(itemOptionResponse);
    }

}
