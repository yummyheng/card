package com.example.card.controller;

import com.example.card.common.ApiResponse;
import com.example.card.dto.CardTradeHistoryDTO;
import com.example.card.service.CardTradeHistoryService;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;

@Validated
@RestController
@RequestMapping("/api/card/trade-history")
public class CardTradeHistoryController {

    @Autowired
    private CardTradeHistoryService cardTradeHistoryService;

    /**
     * 查询所有卡片交易历史
     */
    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<CardTradeHistoryDTO>>> getAll() {
        List<CardTradeHistoryDTO> histories = cardTradeHistoryService.listAll();
        return ResponseEntity.ok(ApiResponse.success(histories));
    }

    /**
     * 分页查询卡片交易历史
     */
    @GetMapping("/page")
    public ResponseEntity<ApiResponse<PageInfo<CardTradeHistoryDTO>>> pageQuery(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(5) int size) {
        PageInfo<CardTradeHistoryDTO> resultPage = cardTradeHistoryService.pageQuery(page, size);
        return ResponseEntity.ok(ApiResponse.success(resultPage));
    }

    /**
     * 查询卡片价格趋势
     */
    @GetMapping("/trend")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPriceTrend(@RequestParam @NotBlank String cardName) {
        Map<String, Object> trendData = cardTradeHistoryService.getPriceTrend(cardName);
        return ResponseEntity.ok(ApiResponse.success(trendData));
    }
}