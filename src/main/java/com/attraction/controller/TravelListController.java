package com.attraction.controller;

import com.attraction.dto.TravelListAddDto;
import com.attraction.service.TravelListService;
import com.attraction.vo.Result;
import com.attraction.vo.TravelListVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户旅游清单接口。
 */
@RestController
@RequestMapping("/api/v1/travel-lists")
@Tag(name = "旅游清单", description = "把 AI 推荐的景点加入个人旅行清单")
@RequiredArgsConstructor
public class TravelListController {

    private final TravelListService travelListService;

    @GetMapping
    @Operation(summary = "查询当前用户清单", description = "按目的地查询当前登录用户的旅行清单")
    public Result<TravelListVo> getCurrentUserList(
            @Parameter(description = "目的地ID", example = "2000000000000000001")
            @RequestParam Long destinationId) {
        return Result.success(travelListService.getCurrentUserList(destinationId));
    }

    @PostMapping("/items")
    @Operation(summary = "加入旅游清单", description = "把勾选的景点加入当前用户在该目的地下的清单")
    public Result<TravelListVo> addAttractions(@Valid @RequestBody TravelListAddDto dto) {
        return Result.success(travelListService.addAttractions(dto));
    }

    @DeleteMapping("/items/{attractionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "移出旅游清单", description = "从当前用户该目的地清单中移除一个景点")
    public void removeAttraction(
            @Parameter(description = "景点ID", example = "2100000000000000001")
            @PathVariable Long attractionId,
            @Parameter(description = "目的地ID", example = "2000000000000000001")
            @RequestParam Long destinationId) {
        travelListService.removeAttraction(destinationId, attractionId);
    }
}