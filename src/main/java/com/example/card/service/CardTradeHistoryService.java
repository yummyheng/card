package com.example.card.service;

import com.example.card.dto.CardTradeHistoryDTO;
import com.example.card.domain.CardTradeHistory;
import com.github.pagehelper.PageInfo;

import java.util.List;
import java.util.Map;

/**
 * 卡片交易历史服务接口
 */
public interface CardTradeHistoryService {
    /**
     * 查询所有卡片交易历史
     */
    List<CardTradeHistoryDTO> listAll();

    /**
     * 分页查询卡片交易历史
     */
    PageInfo<CardTradeHistoryDTO> pageQuery(int page, int size);

    /**
     * 获取卡片价格趋势
     */
    Map<String, Object> getPriceTrend(String cardName);
}