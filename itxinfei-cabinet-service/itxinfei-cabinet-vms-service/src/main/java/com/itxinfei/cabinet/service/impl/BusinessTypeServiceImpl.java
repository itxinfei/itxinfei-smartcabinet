package com.itxinfei.cabinet.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itxinfei.cabinet.dao.BusinessTypeDao;
import com.itxinfei.cabinet.entity.BusinessTypeEntity;
import com.itxinfei.cabinet.service.BusinessTypeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BusinessTypeServiceImpl extends ServiceImpl<BusinessTypeDao, BusinessTypeEntity> implements BusinessTypeService {
}
