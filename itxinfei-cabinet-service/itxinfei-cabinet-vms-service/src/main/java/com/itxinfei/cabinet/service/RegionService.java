package com.itxinfei.cabinet.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itxinfei.cabinet.entity.RegionEntity;
import com.itxinfei.cabinet.http.viewModel.RegionReq;
import com.itxinfei.cabinet.viewmodel.Pager;

public interface RegionService extends IService<RegionEntity> {
    /**
     * 分页搜索
     * @param pageIndex
     * @param pageSize
     * @param name
     * @return
     */
    Pager<RegionEntity> search(Long pageIndex, Long pageSize, String name);

    /**
     * 添加区域
     * @param req
     * @return
     */
    Boolean add(RegionReq req);

    /**
     * 获取区域详情
     * @param regionId
     * @return
     */
    RegionEntity findById(Long regionId);

    /**
     * 删除区域
     * @param regionId
     * @return
     */
    Boolean delete(Long regionId);
}
