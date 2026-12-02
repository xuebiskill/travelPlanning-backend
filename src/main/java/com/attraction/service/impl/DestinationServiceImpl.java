package com.attraction.service.impl;

import com.attraction.constants.DestinationConstant;
import com.attraction.dto.DestinationCreateDto;
import com.attraction.entity.Destination;
import com.attraction.entity.Region;
import com.attraction.exception.BizException;
import com.attraction.mapper.DestinationMapper;
import com.attraction.mapper.RegionMapper;
import com.attraction.service.DestinationService;
import com.attraction.service.OssService;
import com.attraction.utils.SnowflakeUtil;
import com.attraction.vo.DestinationVo;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 目的地业务实现。
 */
@Service
@RequiredArgsConstructor
public class DestinationServiceImpl implements DestinationService {

    private final DestinationMapper destinationMapper;
    private final RegionMapper regionMapper;
    private final OssService ossService;

    @Override
    public List<DestinationVo> listEnabled() {
        return destinationMapper.selectEnabled().stream()
                .map(this::toVo)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<DestinationVo> addFromRegions(DestinationCreateDto dto) {
        List<Long> ids = dto.getRegionIds() == null
                ? List.of()
                : dto.getRegionIds().stream().filter(Objects::nonNull).distinct().toList();
        if (ids.isEmpty()) {
            throw new BizException(DestinationConstant.REGION_IDS_EMPTY);
        }
        List<Region> regions = regionMapper.selectByIds(ids);
        if (regions.size() != ids.size()) {
            throw new BizException(DestinationConstant.REGION_NOT_FOUND);
        }
        List<DestinationVo> result = new ArrayList<>();
        for (Region region : regions) {
            Destination destination = destinationMapper.selectByName(region.getName());
            if (destination == null) {
                destination = buildFromRegion(region);
                try {
                    destinationMapper.insert(destination);
                } catch (DuplicateKeyException e) {
                    /* 并发重复插入时回查一次 */
                    destination = destinationMapper.selectByName(region.getName());
                    if (destination == null) {
                        continue;
                    }
                }
            }
            result.add(toVo(destination));
        }
        return result;
    }

    /** 用地区目录项构建 destination */
    private Destination buildFromRegion(Region region) {
        LocalDateTime now = LocalDateTime.now();
        Destination destination = new Destination();
        destination.setId(SnowflakeUtil.nextId());
        destination.setName(region.getName());
        destination.setCountry("中国");
        destination.setProvince(region.getProvince() == null ? region.getName() : region.getProvince());
        destination.setCity(region.getName());
        destination.setSummary(region.getSummary());
        destination.setCoverImage(ossService.buildDestinationCoverUrl(region.getName()));
        destination.setHot(0);
        destination.setState("ENABLED");
        destination.setSort(region.getSort() == null ? 0 : region.getSort());
        destination.setDeleted(0);
        destination.setCreateTime(now);
        destination.setUpdateTime(now);
        return destination;
    }

    /** 实体转出参，只保留前端展示需要的字段 */
    private DestinationVo toVo(Destination destination) {
        DestinationVo vo = new DestinationVo();
        vo.setId(destination.getId());
        vo.setName(destination.getName());
        vo.setCountry(destination.getCountry());
        vo.setProvince(destination.getProvince());
        vo.setCity(destination.getCity());
        vo.setSummary(destination.getSummary());
        vo.setCoverImage(destination.getCoverImage());
        vo.setHot(destination.getHot());
        return vo;
    }
}