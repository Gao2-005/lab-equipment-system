package com.graduation.lab.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.graduation.lab.entity.Device;
import org.apache.ibatis.annotations.Select;

public interface DeviceMapper extends BaseMapper<Device> {

    @Select("SELECT id FROM device WHERE id = #{id} FOR UPDATE")
    Long lockById(Long id);
}


