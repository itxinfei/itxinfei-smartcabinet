package com.itxinfei.cabinet.service.impl;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itxinfei.cabinet.dao.TaskTypeDao;
import com.itxinfei.cabinet.entity.TaskTypeEntity;
import com.itxinfei.cabinet.service.TaskTypeService;
import org.springframework.stereotype.Service;

@Service
public class TaskTypeServiceImpl extends ServiceImpl<TaskTypeDao,TaskTypeEntity> implements TaskTypeService{
}
