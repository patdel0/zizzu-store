package com.zizzu.products.dto;


import org.springframework.data.domain.Page;

public record PageResponse(String greeting, Page<ProductResponse> page) {}
