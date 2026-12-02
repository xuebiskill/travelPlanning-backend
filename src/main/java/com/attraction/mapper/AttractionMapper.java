package com.attraction.mapper;

import com.attraction.entity.Attraction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 景点数据访问接口。
 */
@Mapper
public interface AttractionMapper {

    /**
     * 查询某个目的地下所有可用景点，按 sort、id 升序。
     *
     * @param destinationId 目的地ID
     * @return 景点列表
     */
    List<Attraction> selectByDestinationId(@Param("destinationId") Long destinationId);

    /**
     * 在校验归属的同时按 ID 批量查询景点。
     *
     * @param ids           景点ID集合，调用方需保证非空
     * @param destinationId 目的地ID
     * @return 属于该目的地的景点列表
     */
    List<Attraction> selectByIdsAndDestination(@Param("ids") List<Long> ids,
                                               @Param("destinationId") Long destinationId);

    /**
     * 按目的地与名称查询未删除景点，用于 AI 生成后去重。
     *
     * @param destinationId 目的地ID
     * @param name          景点名称
     * @return 景点对象，不存在返回 null
     */
    Attraction selectByDestinationAndName(@Param("destinationId") Long destinationId,
                                          @Param("name") String name);

    /**
     * 新增景点（AI 生成后落库）。
     *
     * @param attraction 景点对象，主键由调用方生成
     * @return 影响行数
     */
    int insert(Attraction attraction);

    /**
     * 统计某目的地已存在的景点数量，用于生成排序值。
     *
     * @param destinationId 目的地ID
     * @return 景点数量
     */
    int countByDestination(@Param("destinationId") Long destinationId);
}