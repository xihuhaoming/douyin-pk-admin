package com.peisong.system.controller;

import com.peisong.common.api.ApiResponse;
import com.peisong.system.dto.MerchantCreateRequest;
import com.peisong.system.entity.Merchant;
import com.peisong.system.service.MerchantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/merchants")
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantService merchantService;

    @PostMapping
    public ApiResponse<Merchant> create(@Valid @RequestBody MerchantCreateRequest request) {
        return ApiResponse.ok(merchantService.create(request));
    }

    @GetMapping
    public ApiResponse<List<Merchant>> list() {
        return ApiResponse.ok(merchantService.list());
    }

    @GetMapping("/{id}")
    public ApiResponse<Merchant> get(@PathVariable Long id) {
        return ApiResponse.ok(merchantService.getById(id));
    }
}
