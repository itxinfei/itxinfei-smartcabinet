package com.itxinfei.cabinet.service.impl;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itxinfei.cabinet.dao.RoleDao;
import com.itxinfei.cabinet.entity.RoleEntity;
import com.itxinfei.cabinet.service.RoleService;
import org.springframework.stereotype.Service;

@Service
public class RoleServiceImpl extends ServiceImpl<RoleDao,RoleEntity> implements RoleService{
}
