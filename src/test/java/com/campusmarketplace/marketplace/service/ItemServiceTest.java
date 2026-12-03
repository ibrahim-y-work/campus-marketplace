package com.campusmarketplace.marketplace.service;

import com.campusmarketplace.marketplace.dto.ItemRegistrationRequest;
import com.campusmarketplace.marketplace.dto.ItemResponse;
import com.campusmarketplace.marketplace.entity.Item;
import com.campusmarketplace.marketplace.entity.User;
import com.campusmarketplace.marketplace.enums.Category;
import com.campusmarketplace.marketplace.enums.Condition;
import com.campusmarketplace.marketplace.enums.ItemStatus;
import com.campusmarketplace.marketplace.exception.BusinessRuleException;
import com.campusmarketplace.marketplace.exception.ResourceNotFoundException;
import com.campusmarketplace.marketplace.repository.ItemRepository;
import com.campusmarketplace.marketplace.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private UserRepository userRepository;

    private ItemService itemService;

    @BeforeEach
    void setUp() {
        itemService = new ItemService(itemRepository, userRepository);
    }

    private User owner() {
        User owner = new User();
        owner.setId(UUID.randomUUID());
        owner.setFirstName("Ahmed");
        owner.setLastName("Ali");
        return owner;
    }

    private ItemRegistrationRequest request(UUID ownerId) {
        return new ItemRegistrationRequest(ownerId, "Calculus Book", "Almost new",
                ItemStatus.AVAILABLE, Condition.GOOD, Category.BOOKS);
    }

    @Test
    void addItem_unknownOwner_throwsNotFound() {
        UUID ownerId = UUID.randomUUID();
        when(userRepository.findById(ownerId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> itemService.addItem(request(ownerId)))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(itemRepository, never()).save(any(Item.class));
    }

    @Test
    void addItem_validRequest_returnsResponseWithOwnerName() {
        User owner = owner();
        when(userRepository.findById(owner.getId())).thenReturn(Optional.of(owner));
        when(itemRepository.save(any(Item.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ItemResponse response = itemService.addItem(request(owner.getId()));

        assertThat(response.name()).isEqualTo("Calculus Book");
        assertThat(response.ownerName()).isEqualTo("Ahmed Ali");
        assertThat(response.category()).isEqualTo("BOOKS");
    }

    @Test
    void updateItem_changingOwner_throwsBusinessRule() {
        User owner = owner();
        Item item = new Item();
        item.setOwner(owner);
        UUID itemId = UUID.randomUUID();
        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));

        assertThatThrownBy(() -> itemService.updateItem(itemId, request(UUID.randomUUID())))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void getItemById_unknownId_throwsNotFound() {
        UUID id = UUID.randomUUID();
        when(itemRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> itemService.getItemById(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getAllItems_unknownSortField_throwsBusinessRule() {
        assertThatThrownBy(() -> itemService.getAllItems(0, 10, "owner.password", "ASC"))
                .isInstanceOf(BusinessRuleException.class);

        verify(itemRepository, never()).findAll(any(Pageable.class));
    }

    @Test
    void getAllItems_clampsPageAndSizeAndAppliesSortDirection() {
        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        when(itemRepository.findAll(pageable.capture())).thenReturn(new PageImpl<>(List.of()));

        itemService.getAllItems(-5, 1000, "name", "ASC");

        assertThat(pageable.getValue().getPageNumber()).isZero();
        assertThat(pageable.getValue().getPageSize()).isEqualTo(ItemService.MAX_PAGE_SIZE);
        assertThat(pageable.getValue().getSort().getOrderFor("name").getDirection())
                .isEqualTo(Sort.Direction.ASC);
    }

    @Test
    void getAllItems_anyDirectionOtherThanAsc_sortsDescending() {
        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        when(itemRepository.findAll(pageable.capture())).thenReturn(new PageImpl<>(List.of()));

        itemService.getAllItems(0, 10, "createdAt", "whatever");

        assertThat(pageable.getValue().getSort().getOrderFor("createdAt").getDirection())
                .isEqualTo(Sort.Direction.DESC);
    }
}
