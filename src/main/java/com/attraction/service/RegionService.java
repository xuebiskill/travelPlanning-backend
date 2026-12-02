package com.attraction.service;

import com.attraction.vo.RegionVo;

import java.util.List;

/**
 * 全国旅游地区目录业务接口。
 */
public interface RegionService {

    /**
     * 查询全国地区目录，供前端选择想去的地方。
     *
     * @return 地区目录列表
     */
    List<RegionVo> listAll();
}