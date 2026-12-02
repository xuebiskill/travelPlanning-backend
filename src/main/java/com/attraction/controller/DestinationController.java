package com.attraction.controller;

import com.attraction.dto.DestinationCreateDto;
import com.attraction.service.DestinationService;
import com.attraction.vo.DestinationVo;
import com.attraction.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 目的地接口。
 */
@RestController
@RequestMapping("/api/v1/destinations")
@Tag(name = "目的地", description = "查询与加入旅游目的地")
@RequiredArgsConstructor
public class DestinationController {

    private final DestinationService destinationService;

    @GetMapping
    @Operation(summary = "查询目的地列表", description = "返回可用旅游目的地，供前端选择去哪个地方")
    public Result<List<DestinationVo>> list() {
        return Result.success(destinationService.listEnabled());
    }

    @PostMapping
    @Operation(summary = "加入目的地", description = "把从全国地区目录中选中的地区批量加入 destination，已存在则复用")
    public Result<List<DestinationVo>> add(@Valid @RequestBody DestinationCreateDto dto) {
        return Result.success(destinationService.addFromRegions(dto));
    }
}