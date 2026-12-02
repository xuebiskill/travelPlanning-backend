package com.attraction.controller;

import com.attraction.service.RegionService;
import com.attraction.vo.RegionVo;
import com.attraction.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 全国旅游地区目录接口。
 */
@RestController
@RequestMapping("/api/v1/regions")
@Tag(name = "全国地区目录", description = "全国各地可选的旅游地区")
@RequiredArgsConstructor
public class RegionController {

    private final RegionService regionService;

    @GetMapping
    @Operation(summary = "查询全国地区目录", description = "返回全国省/市地区，供前端选择后点击加入目的地")
    public Result<List<RegionVo>> list() {
        return Result.success(regionService.listAll());
    }
}