package com.attraction.service.impl;

import com.attraction.entity.Region;
import com.attraction.mapper.RegionMapper;
import com.attraction.service.RegionService;
import com.attraction.vo.RegionVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 全国旅游地区目录业务实现。
 */
@Service
@RequiredArgsConstructor
public class RegionServiceImpl implements RegionService {

    private final RegionMapper regionMapper;

    @Override
    public List<RegionVo> listAll() {
        return regionMapper.selectAll().stream()
                .map(this::toVo)
                .toList();
    }

    /** 实体转出参 */
    private RegionVo toVo(Region region) {
        RegionVo vo = new RegionVo();
        vo.setId(region.getId());
        vo.setName(region.getName());
        vo.setType(region.getType());
        vo.setProvince(region.getProvince());
        vo.setSummary(region.getSummary());
        vo.setSort(region.getSort());
        return vo;
    }
}