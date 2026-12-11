package com.itxinfei.cabinet.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itxinfei.cabinet.entity.VmStatusInfoEntity;
import com.itxinfei.cabinet.http.viewModel.VmStatusVM;
import com.itxinfei.cabinet.viewmodel.Pager;

import java.io.IOException;

public interface VmStatusInfoService extends IService<VmStatusInfoEntity> {
    Pager<VmStatusVM> getAll(long pageIndex, long pageSize);
    void setVmStatus(String innerCode,String statusCode,boolean status) throws IOException;
    VmStatusVM getVMStatus(String innerCode);
    boolean isOnline(String innerCode);
    Pager<VmStatusVM> getAllTrouble(long pageIndex, long pageSize);
}
