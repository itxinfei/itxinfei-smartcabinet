package com.itxinfei.cabinet.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itxinfei.cabinet.dao.AreaDao;
import com.itxinfei.cabinet.entity.AreaEntity;
import com.itxinfei.cabinet.service.AreaService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AreaServiceImpl extends ServiceImpl<AreaDao,AreaEntity> implements AreaService{
    @Override
    public List<AreaEntity> getAllRootAreaList() {
        return this.getAllChildren(0);
    }

    @Override
    public List<AreaEntity> getAllChildren(int parentId) {
        QueryWrapper<AreaEntity> qw = new QueryWrapper<>();
        qw.lambda().eq(AreaEntity::getParentId,parentId);

        return this.list(qw);
    }
}
