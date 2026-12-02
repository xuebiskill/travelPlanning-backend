package com.attraction.service;

import com.attraction.dto.TravelListAddDto;
import com.attraction.vo.TravelListVo;

/**
 * 用户旅游清单业务接口。
 */
public interface TravelListService {

    /**
     * 把勾选的景点加入当前用户在该目的地下的清单，重复加入自动去重。
     *
     * @param dto 目的地ID与景点ID列表
     * @return 更新后的清单
     * @throws com.attraction.exception.BizException 未登录、目的地不存在或景点不属于该目的地时抛出
     */
    TravelListVo addAttractions(TravelListAddDto dto);

    /**
     * 查询当前用户在某目的地下的清单，未创建时返回空清单。
     *
     * @param destinationId 目的地ID
     * @return 清单视图
     * @throws com.attraction.exception.BizException 未登录或目的地不存在时抛出
     */
    TravelListVo getCurrentUserList(Long destinationId);

    /**
     * 从当前用户某目的地清单中移除一个景点。
     *
     * @param destinationId 目的地ID
     * @param attractionId  景点ID
     * @throws com.attraction.exception.BizException 未登录或目的地不存在时抛出
     */
    void removeAttraction(Long destinationId, Long attractionId);
}