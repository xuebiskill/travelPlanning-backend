package com.attraction.mapper;

import com.attraction.entity.Region;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 全国旅游地区目录数据访问接口。
 */
@Mapper
public interface RegionMapper {

    /**
     * 查询全部地区目录，按 sort、id 升序。
     *
     * @return 地区目录列表
     */
    List<Region> selectAll();

    /**
     * 按 ID 批量查询地区，用于“选中的地区加入 destination”。
     *
     * @param ids 地区ID集合，调用方需保证非空
     * @return 地区列表
     */
    List<Region> selectByIds(@Param("ids") List<Long> ids);
}