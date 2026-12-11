package com.itxinfei.cabinet.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itxinfei.cabinet.entity.TaskCollectEntity;

import java.time.LocalDate;
import java.util.List;


public interface TaskCollectService extends IService<TaskCollectEntity>{


    /**
     * 获取工单报表
     * @param start
     * @param end
     * @return
     */
    List<TaskCollectEntity> getTaskReport(LocalDate start, LocalDate end);



}
