package com.peisong.system.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.peisong.common.exception.BizException;
import com.peisong.system.dto.MerchantCreateRequest;
import com.peisong.system.entity.Merchant;
import com.peisong.system.mapper.MerchantMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MerchantService {

    private final MerchantMapper merchantMapper;

    @Transactional
    public Merchant create(MerchantCreateRequest request) {
        Merchant merchant = new Merchant();
        merchant.setName(request.name().trim());
        merchant.setContactName(request.contactName());
        merchant.setContactPhone(request.contactPhone());
        merchant.setStatus(1);
        merchantMapper.insert(merchant);
        return merchantMapper.selectById(merchant.getId());
    }

    public List<Merchant> list() {
        return merchantMapper.selectList(
                Wrappers.<Merchant>lambdaQuery().orderByDesc(Merchant::getId)
        );
    }

    public Merchant getById(Long id) {
        Merchant merchant = merchantMapper.selectById(id);
        if (merchant == null) {
            throw new BizException(404, "商户不存在");
        }
        return merchant;
    }
}
