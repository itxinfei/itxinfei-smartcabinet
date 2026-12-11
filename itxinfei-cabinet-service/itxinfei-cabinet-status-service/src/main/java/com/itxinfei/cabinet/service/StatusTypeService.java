package com.itxinfei.cabinet.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itxinfei.cabinet.entity.StatusTypeEntity;

public interface StatusTypeService extends IService<StatusTypeEntity> {
    String getByCode(String code);
}
