package com.college.loans.dto.response;

import com.college.loans.entity.Item;
import com.college.loans.entity.ItemStatus;

public record ItemResponse(Long id, String barcode, String name, Long categoryId, String category, ItemStatus status) {

    public static ItemResponse from(Item item) {
        return new ItemResponse(item.getId(), item.getBarcode(), item.getName(),
                item.getCategory().getId(), item.getCategory().getName(), item.getStatus());
    }
}
