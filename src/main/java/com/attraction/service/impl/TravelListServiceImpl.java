package com.attraction.service.impl;

import com.attraction.constants.AiConstant;
import com.attraction.dto.TravelListAddDto;
import com.attraction.entity.Attraction;
import com.attraction.entity.Destination;
import com.attraction.entity.TravelList;
import com.attraction.entity.TravelListItem;
import com.attraction.entity.User;
import com.attraction.enums.TravelState;
import com.attraction.exception.BizException;
import com.attraction.mapper.AttractionMapper;
import com.attraction.mapper.DestinationMapper;
import com.attraction.mapper.TravelListMapper;
import com.attraction.mapper.UserMapper;
import com.attraction.service.TravelListService;
import com.attraction.utils.SnowflakeUtil;
import com.attraction.utils.ThreadLocalUtil;
import com.attraction.vo.TravelListVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 用户旅游清单业务实现。
 * 一个用户在一个目的地只有一份清单，重复加入同一景点自动去重。
 */
@Service
@RequiredArgsConstructor
public class TravelListServiceImpl implements TravelListService {

    private final UserMapper userMapper;
    private final DestinationMapper destinationMapper;
    private final AttractionMapper attractionMapper;
    private final TravelListMapper travelListMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TravelListVo addAttractions(TravelListAddDto dto) {
        User user = currentUser();
        Destination destination = requireDestination(dto.getDestinationId());
        List<Long> ids = dto.getAttractionIds() == null
                ? List.of()
                : dto.getAttractionIds().stream().filter(Objects::nonNull).distinct().toList();
        if (ids.isEmpty()) {
            throw new BizException(AiConstant.ATTRACTION_IDS_EMPTY);
        }
        /* 一次性查出并校验归属，数量对不上说明有不属于该目的地的景点 */
        List<Attraction> attractions = attractionMapper.selectByIdsAndDestination(ids, destination.getId());
        if (attractions.size() != ids.size()) {
            throw new BizException(AiConstant.ATTRACTION_NOT_BELONG);
        }
        TravelList list = travelListMapper.selectByUserIdAndDestination(user.getId(), destination.getId());
        if (list == null) {
            list = createList(user.getId(), destination);
        }
        int sort = travelListMapper.selectItemViewsByListId(list.getId()).size();
        LocalDateTime now = LocalDateTime.now();
        for (Attraction attraction : attractions) {
            if (travelListMapper.countItem(list.getId(), attraction.getId()) > 0) {
                continue;
            }
            TravelListItem item = new TravelListItem();
            item.setId(SnowflakeUtil.nextId());
            item.setTravelListId(list.getId());
            item.setAttractionId(attraction.getId());
            item.setSort(sort++);
            item.setNote(null);
            item.setCreateTime(now);
            travelListMapper.insertItem(item);
        }
        return buildVo(list, destination);
    }

    @Override
    public TravelListVo getCurrentUserList(Long destinationId) {
        User user = currentUser();
        Destination destination = requireDestination(destinationId);
        TravelList list = travelListMapper.selectByUserIdAndDestination(user.getId(), destination.getId());
        if (list == null) {
            /* 还没建过清单时返回空结构，前端可直接展示空列表 */
            TravelListVo vo = new TravelListVo();
            vo.setDestinationId(destination.getId());
            vo.setDestinationName(destination.getName());
            vo.setItems(List.of());
            return vo;
        }
        return buildVo(list, destination);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeAttraction(Long destinationId, Long attractionId) {
        User user = currentUser();
        Destination destination = requireDestination(destinationId);
        TravelList list = travelListMapper.selectByUserIdAndDestination(user.getId(), destination.getId());
        if (list == null) {
            return;
        }
        travelListMapper.deleteItem(list.getId(), attractionId);
    }

    /** 从登录态取当前用户 */
    private User currentUser() {
        String phone = ThreadLocalUtil.get();
        if (phone == null || phone.isBlank()) {
            throw new BizException(AiConstant.NOT_LOGIN);
        }
        User user = userMapper.selectByPhone(phone);
        if (user == null) {
            throw new BizException(AiConstant.USER_NOT_FOUND);
        }
        return user;
    }

    /** 目的地必须存在 */
    private Destination requireDestination(Long destinationId) {
        if (destinationId == null) {
            throw new BizException(AiConstant.DESTINATION_NOT_FOUND);
        }
        Destination destination = destinationMapper.selectById(destinationId);
        if (destination == null) {
            throw new BizException(AiConstant.DESTINATION_NOT_FOUND);
        }
        return destination;
    }

    /** 新建一份清单 */
    private TravelList createList(Long userId, Destination destination) {
        LocalDateTime now = LocalDateTime.now();
        TravelList list = new TravelList();
        list.setId(SnowflakeUtil.nextId());
        list.setUserId(userId);
        list.setDestinationId(destination.getId());
        list.setTitle(destination.getName() + "旅行清单");
        list.setState(TravelState.PLANNING.name());
        list.setCreateTime(now);
        list.setUpdateTime(now);
        travelListMapper.insertTravelList(list);
        return list;
    }

    /** 组装清单出参 */
    private TravelListVo buildVo(TravelList list, Destination destination) {
        TravelListVo vo = new TravelListVo();
        vo.setId(list.getId());
        vo.setDestinationId(destination.getId());
        vo.setDestinationName(destination.getName());
        vo.setTitle(list.getTitle());
        vo.setState(list.getState());
        vo.setItems(travelListMapper.selectItemViewsByListId(list.getId()));
        vo.setCreateTime(list.getCreateTime());
        return vo;
    }
}