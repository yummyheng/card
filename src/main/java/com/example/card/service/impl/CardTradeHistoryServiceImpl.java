package com.example.card.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.example.card.dto.CardTradeHistoryDTO;
import com.example.card.domain.CardTradeHistory;
import com.example.card.repository.CardTradeHistoryRepository;
import com.example.card.service.CardTradeHistoryService;
import org.springframework.cache.annotation.Cacheable;
import com.example.card.mapper.CardTradeHistoryMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CardTradeHistoryServiceImpl implements CardTradeHistoryService {

    @Autowired
    private CardTradeHistoryRepository cardTradeHistoryRepository;

    @Autowired
    private CardTradeHistoryMapper mapper;

    @Override
    @Cacheable(value = "cardTradeHistory", key = "'all'")
    public List<CardTradeHistoryDTO> listAll() {
        log.info("查询所有卡片交易历史");
        QueryWrapper<CardTradeHistory> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("created_at");
        List<CardTradeHistory> tradeHistories = cardTradeHistoryRepository.selectList(queryWrapper);
        return tradeHistories.stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public PageInfo<CardTradeHistoryDTO> pageQuery(int page, int size) {
        // 开始分页
        PageHelper.startPage(page, size);
        // 查询数据并按创建时间倒序排列
        QueryWrapper<CardTradeHistory> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("created_at");
        List<CardTradeHistory> tradeHistories = cardTradeHistoryRepository.selectList(queryWrapper);
        // 创建原始分页信息
        PageInfo<CardTradeHistory> historyPageInfo = new PageInfo<>(tradeHistories);
        // 转换为DTO
        List<CardTradeHistoryDTO> dtoList = tradeHistories.stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
        // 创建DTO分页信息并复制分页属性
        PageInfo<CardTradeHistoryDTO> dtoPageInfo = new PageInfo<>(dtoList);
        dtoPageInfo.setTotal(historyPageInfo.getTotal());
        dtoPageInfo.setPages(historyPageInfo.getPages());
        dtoPageInfo.setPageNum(historyPageInfo.getPageNum());
        dtoPageInfo.setPageSize(size);
        dtoPageInfo.setSize(historyPageInfo.getSize());
        dtoPageInfo.setStartRow(historyPageInfo.getStartRow());
        dtoPageInfo.setEndRow(historyPageInfo.getEndRow());
        dtoPageInfo.setPrePage(historyPageInfo.getPrePage());
        dtoPageInfo.setNextPage(historyPageInfo.getNextPage());
        dtoPageInfo.setIsFirstPage(historyPageInfo.isIsFirstPage());
        dtoPageInfo.setIsLastPage(historyPageInfo.isIsLastPage());
        dtoPageInfo.setHasPreviousPage(historyPageInfo.isHasPreviousPage());
        dtoPageInfo.setHasNextPage(historyPageInfo.isHasNextPage());
        dtoPageInfo.setNavigatePages(historyPageInfo.getNavigatePages());
        dtoPageInfo.setNavigatepageNums(historyPageInfo.getNavigatepageNums());
        dtoPageInfo.setNavigateFirstPage(historyPageInfo.getNavigateFirstPage());
        dtoPageInfo.setNavigateLastPage(historyPageInfo.getNavigateLastPage());
        return dtoPageInfo;
    }

    @Override
    @Cacheable(value = "cardTradeHistory", key = "'trend_' + #cardName")
    public Map<String, Object> getPriceTrend(String cardName) {
        log.info("查询卡片[{}]的价格趋势", cardName);
        // Query all records for the given card name
        QueryWrapper<CardTradeHistory> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("card_name", cardName)
                .orderByDesc("created_at");
        List<CardTradeHistory> histories = cardTradeHistoryRepository.selectList(queryWrapper);

        // Prepare response data
        Map<String, Object> response = new HashMap<>();

        if (histories.isEmpty()) {
            log.warn("卡片[{}]的价格趋势查询结果为空", cardName);
            response.put("code", 404);
            response.put("cardName", cardName);
            response.put("message", "No data found");
            response.put("dataPoints", Collections.emptyList());
            response.put("statistics", Collections.emptyMap());
            return response;
        }

        // Extract data points (using createdAt for time)
        List<Map<String, Object>> dataPoints = histories.stream()
                .map(history -> {
                    Map<String, Object> point = new HashMap<>();
                    point.put("time", history.getCreatedAt()); // Use actual creation time
                    point.put("price", history.getPrice());
                    return point;
                })
                .collect(Collectors.toList());

        // Calculate statistics
        List<BigDecimal> prices = histories.stream()
                .map(CardTradeHistory::getPrice)
                .collect(Collectors.toList());

        BigDecimal averagePrice = prices.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(prices.size()), 2, BigDecimal.ROUND_HALF_UP);

        BigDecimal minPrice = Collections.min(prices);
        BigDecimal maxPrice = Collections.max(prices);
        BigDecimal latestPrice = prices.get(prices.size() - 1);

        Map<String, Object> statistics = new HashMap<>();
        statistics.put("averagePrice", averagePrice);
        statistics.put("minPrice", minPrice);
        statistics.put("maxPrice", maxPrice);
        statistics.put("latestPrice", latestPrice);
        statistics.put("totalTransactions", prices.size());

        // Build response
        response.put("code", 200);
        response.put("message", "Success");
        response.put("cardName", cardName);
        response.put("dataPoints", dataPoints);
        response.put("statistics", statistics);

        return response;
    }
}