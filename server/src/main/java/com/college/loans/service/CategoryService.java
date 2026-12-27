package com.college.loans.service;

import com.college.loans.dto.response.CategoryResponse;
import com.college.loans.repository.CategoryRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public List<CategoryResponse> getAll() {
        return categoryRepository.findAllByOrderByName().stream().map(CategoryResponse::from).toList();
    }
}
