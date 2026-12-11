package com.itxinfei.cabinet.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.cabinet.entity.RegionEntity;
import org.apache.ibatis.annotations.*;

@Mapper
public interface RegionDao extends BaseMapper<RegionEntity> {
    @Results(id = "regionMap",value = {
            @Result(property = "id",column = "id"),
            @Result(property = "nodeCount",column = "id",one = @One(select = "com.itxinfei.cabinet.dao.NodeDao.getCountByRegion"))
    })
    @Select("select * from tb_region where id=#{id}")
    RegionEntity getById(Long id);
}
