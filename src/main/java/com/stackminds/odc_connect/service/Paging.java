package com.stackminds.odc_connect.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/** Règle commune des listes : taille plafonnée, tri imposé (celui du client est ignoré). */
final class Paging {

    private static final int MAX_SIZE = 100;

    static Pageable sorted(Pageable pageable, Sort sort) {
        return PageRequest.of(pageable.getPageNumber(), Math.min(pageable.getPageSize(), MAX_SIZE), sort);
    }

    private Paging() {
    }
}
