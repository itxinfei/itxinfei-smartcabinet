package com.itxinfei.cabinet.service.impl;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itxinfei.cabinet.dao.TaskStatusTypeDao;
import com.itxinfei.cabinet.entity.TaskStatusTypeEntity;
import com.itxinfei.cabinet.service.TaskStatusTypeService;
import org.springframework.stereotype.Service;

@Service
public class TaskStatusTypeServiceImpl extends ServiceImpl<TaskStatusTypeDao,TaskStatusTypeEntity> implements TaskStatusTypeService{
}