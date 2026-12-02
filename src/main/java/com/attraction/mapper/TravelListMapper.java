package com.attraction.mapper;

import com.attraction.entity.TravelList;
import com.attraction.entity.TravelListItem;
import com.attraction.vo.TravelListItemVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 旅游清单与清单项数据访问接口。
 */
@Mapper
public interface TravelListMapper {

    /**
     * 按用户与目的地查询清单。
     *
     * @param userId        用户ID
     * @param destinationId 目的地ID
     * @return 清单对象，不存在返回 null
     */
    TravelList selectByUserIdAndDestination(@Param("userId") Long userId,
                                            @Param("destinationId") Long destinationId);

    /**
     * 新增一份清单。
     *
     * @param travelList 清单对象，主键由调用方生成
     * @return 影响行数
     */
    int insertTravelList(TravelList travelList);

    /**
     * 统计清单中是否已存在某个景点。
     *
     * @param travelListId 清单ID
     * @param attractionId 景点ID
     * @return 已存在的条数
     */
    int countItem(@Param("travelListId") Long travelListId,
                  @Param("attractionId") Long attractionId);

    /**
     * 新增一个清单项。
     *
     * @param item 清单项对象，主键由调用方生成
     * @return 影响行数
     */
    int insertItem(TravelListItem item);

    /**
     * 从清单中移除某个景点。
     *
     * @param travelListId 清单ID
     * @param attractionId 景点ID
     * @return 影响行数
     */
    int deleteItem(@Param("travelListId") Long travelListId,
                   @Param("attractionId") Long attractionId);

    /**
     * 查询清单项视图，联表带出景点名称、封面与地址。
     *
     * @param travelListId 清单ID
     * @return 清单项视图列表
     */
    List<TravelListItemVo> selectItemViewsByListId(@Param("travelListId") Long travelListId);
}