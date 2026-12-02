package com.attraction.service;

import com.attraction.dto.DestinationCreateDto;
import com.attraction.vo.DestinationVo;

import java.util.List;

/**
 * 目的地业务接口。
 */
public interface DestinationService {

    /**
     * 查询可用目的地列表，供前端选择“去哪个旅游地”。
     *
     * @return 目的地列表，按排序值升序
     */
    List<DestinationVo> listEnabled();

    /**
     * 把从全国地区目录中选中的地区批量加入 destination（已存在则复用，不重复建）。
     *
     * @param dto 选中的地区ID列表
     * @return 加入后的目的地列表
     * @throws com.attraction.exception.BizException 未选地区或地区不存在时抛出
     */
    List<DestinationVo> addFromRegions(DestinationCreateDto dto);
}