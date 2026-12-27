package com.college.loans.service;

import com.college.loans.dto.request.ItemRequest;
import com.college.loans.dto.response.ItemResponse;
import com.college.loans.entity.Category;
import com.college.loans.entity.Item;
import com.college.loans.entity.ItemStatus;
import com.college.loans.exception.BadRequestException;
import com.college.loans.exception.ConflictException;
import com.college.loans.exception.NotFoundException;
import com.college.loans.repository.CategoryRepository;
import com.college.loans.repository.ItemRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The equipment catalog (U4) and the search for free items (S1.1). */
@Service
@RequiredArgsConstructor
@Transactional
public class ItemService {

    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final AuditService auditService;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<ItemResponse> getCatalog() {
        return itemRepository.findCatalog().stream().map(ItemResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ItemResponse> getAvailable(LocalDate from, LocalDate to, Long categoryId) {
        if (to.isBefore(from)) {
            throw new BadRequestException("תאריך ההחזרה לא יכול להיות לפני תאריך האיסוף");
        }
        return itemRepository.findAvailable(from, to, categoryId, LocalDate.now(clock)).stream()
                .map(ItemResponse::from)
                .toList();
    }

    public ItemResponse add(ItemRequest request) {
        String barcode = request.barcode().trim();
        checkBarcodeIsFree(barcode, null);
        Item item = itemRepository.save(new Item(barcode, request.name().trim(), findCategory(request.categoryId())));
        auditService.record("items", item.getId(), "INSERT", "barcode=" + barcode + ", name=" + item.getName());
        return ItemResponse.from(item);
    }

    public ItemResponse update(Long id, ItemRequest request) {
        Item item = findItem(id);
        String barcode = request.barcode().trim();
        checkBarcodeIsFree(barcode, id);
        item.setBarcode(barcode);
        item.setName(request.name().trim());
        item.setCategory(findCategory(request.categoryId()));
        auditService.record("items", id, "UPDATE", "barcode=" + barcode + ", name=" + item.getName());
        return ItemResponse.from(item);
    }

    public ItemResponse changeStatus(Long id, ItemStatus status) {
        Item item = findItem(id);
        auditService.record("items", id, "UPDATE", "status: " + item.getStatus() + " -> " + status);
        item.setStatus(status);
        return ItemResponse.from(item);
    }

    private void checkBarcodeIsFree(String barcode, Long ownId) {
        itemRepository.findByBarcode(barcode)
                .filter(other -> !other.getId().equals(ownId))
                .ifPresent(other -> {
                    throw new ConflictException("הברקוד " + barcode + " כבר קיים בקטלוג");
                });
    }

    private Item findItem(Long id) {
        return itemRepository.findById(id).orElseThrow(() -> new NotFoundException("הפריט לא נמצא"));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> new NotFoundException("הקטגוריה לא נמצאה"));
    }
}
