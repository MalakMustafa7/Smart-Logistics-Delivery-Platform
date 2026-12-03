package com.example.smartlogistics.mapper;

import com.example.smartlogistics.dto.PageResponseDTO;
import org.springframework.data.domain.Page;

public class PageMapper {
    public static <T> PageResponseDTO<T> toPageResponseDTO(Page<T> page) {
        return new PageResponseDTO<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }
}
