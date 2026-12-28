package com.stackminds.odc_connect.dto;

import java.util.List;
import org.springframework.data.domain.Page;

/** Enveloppe de pagination ; {@code page} commence à 0. */
public record PageResponseDTO<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <T> PageResponseDTO<T> from(Page<T> page) {
        return new PageResponseDTO<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
