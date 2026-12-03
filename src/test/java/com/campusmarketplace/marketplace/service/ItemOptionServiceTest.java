package com.campusmarketplace.marketplace.service;

import com.campusmarketplace.marketplace.dto.ItemOptionRegistrationRequest;
import com.campusmarketplace.marketplace.dto.ItemOptionResponse;
import com.campusmarketplace.marketplace.entity.Item;
import com.campusmarketplace.marketplace.entity.ItemOption;
import com.campusmarketplace.marketplace.enums.ItemOptionStatus;
import com.campusmarketplace.marketplace.enums.OptionType;
import com.campusmarketplace.marketplace.exception.BusinessRuleException;
import com.campusmarketplace.marketplace.exception.DuplicateResourceException;
import com.campusmarketplace.marketplace.exception.ResourceNotFoundException;
import com.campusmarketplace.marketplace.repository.ItemOptionRepository;
import com.campusmarketplace.marketplace.repository.ItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ItemOptionServiceTest {

    @Mock
    private ItemOptionRepository optionRepository;

    @Mock
    private ItemRepository itemRepository;

    private ItemOptionService optionService;

    @BeforeEach
    void setUp() {
        optionService = new ItemOptionService(optionRepository, itemRepository);
    }

    private Item item() {
        Item item = new Item();
        item.setId(UUID.randomUUID());
        return item;
    }

    private ItemOptionRegistrationRequest request(UUID itemId, OptionType type, BigDecimal price) {
        return new ItemOptionRegistrationRequest(itemId, type, ItemOptionStatus.AVAILABLE, price);
    }

    private ItemOption option(Item item, OptionType type) {
        ItemOption option = new ItemOption();
        option.setId(UUID.randomUUID());
        option.setItem(item);
        option.setOptionType(type);
        option.setItemOptionStatus(ItemOptionStatus.AVAILABLE);
        return option;
    }

    @Test
    void addItemOption_sellWithoutPrice_throwsBusinessRule() {
        assertThatThrownBy(() -> optionService.addItemOption(request(UUID.randomUUID(), OptionType.SELL, null)))
                .isInstanceOf(BusinessRuleException.class);

        verify(optionRepository, never()).save(any(ItemOption.class));
    }

    @Test
    void addItemOption_unknownItem_throwsNotFound() {
        UUID itemId = UUID.randomUUID();
        when(itemRepository.findById(itemId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> optionService.addItemOption(request(itemId, OptionType.BORROW, null)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void addItemOption_typeAlreadyExistsOnItem_throwsDuplicate() {
        Item item = item();
        when(itemRepository.findById(item.getId())).thenReturn(Optional.of(item));
        when(optionRepository.existsByItem_IdAndOptionType(item.getId(), OptionType.SELL)).thenReturn(true);

        assertThatThrownBy(() -> optionService.addItemOption(request(item.getId(), OptionType.SELL, BigDecimal.TEN)))
                .isInstanceOf(DuplicateResourceException.class);

        verify(optionRepository, never()).save(any(ItemOption.class));
    }

    @Test
    void addItemOption_borrowWithoutPrice_isAllowed() {
        Item item = item();
        when(itemRepository.findById(item.getId())).thenReturn(Optional.of(item));
        when(optionRepository.save(any(ItemOption.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ItemOptionResponse response = optionService.addItemOption(request(item.getId(), OptionType.BORROW, null));

        assertThat(response.optionType()).isEqualTo("BORROW");
        assertThat(response.price()).isNull();
        assertThat(response.itemId()).isEqualTo(item.getId());
    }

    @Test
    void updateItemOption_changingParentItem_throwsBusinessRule() {
        ItemOption existing = option(item(), OptionType.SELL);
        when(optionRepository.findById(existing.getId())).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> optionService.updateItemOption(existing.getId(),
                request(UUID.randomUUID(), OptionType.SELL, BigDecimal.TEN)))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void updateItemOption_switchingToTypeThatAlreadyExists_throwsDuplicate() {
        Item item = item();
        ItemOption existing = option(item, OptionType.BORROW);
        when(optionRepository.findById(existing.getId())).thenReturn(Optional.of(existing));
        when(optionRepository.existsByItem_IdAndOptionType(item.getId(), OptionType.SELL)).thenReturn(true);

        assertThatThrownBy(() -> optionService.updateItemOption(existing.getId(),
                request(item.getId(), OptionType.SELL, BigDecimal.TEN)))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void updateItemOption_validChange_updatesFields() {
        Item item = item();
        ItemOption existing = option(item, OptionType.SELL);
        when(optionRepository.findById(existing.getId())).thenReturn(Optional.of(existing));

        ItemOptionResponse response = optionService.updateItemOption(existing.getId(),
                request(item.getId(), OptionType.SELL, new BigDecimal("150.00")));

        assertThat(response.price()).isEqualByComparingTo("150.00");
    }
}
