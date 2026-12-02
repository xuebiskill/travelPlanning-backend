package com.attraction.mapper;

import com.attraction.entity.Destination;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 目的地数据访问接口。
 */
@Mapper
public interface DestinationMapper {

    /**
     * 按主键查询未删除的目的地。
     *
     * @param id 目的地ID
     * @return 目的地对象，不存在返回 null
     */
    Destination selectById(@Param("id") Long id);

    /**
     * 按名称查询未删除的目的地，用于 AI 生成景点前判断是否已建档。
     *
     * @param name 目的地名称
     * @return 目的地对象，不存在返回 null
     */
    Destination selectByName(@Param("name") String name);

    /**
     * 查询所有可用的目的地，按 sort、id 升序。
     *
     * @return 可用目的地列表
     */
    List<Destination> selectEnabled();

    /**
     * 新增目的地（AI 生成景点时，若目的地不在库中则自动建档）。
     *
     * @param destination 目的地对象，主键由调用方生成
     * @return 影响行数
     */
    int insert(Destination destination);
}