package com.example.card;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.pagehelper.PageInfo;

import com.example.card.domain.CardTradeHistory;
import com.example.card.dto.CardTradeHistoryDTO;
import com.example.card.service.impl.CardTradeHistoryServiceImpl;
import com.example.card.mapper.CardTradeHistoryMapper;
import com.example.card.repository.CardTradeHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.isNull;

@ExtendWith(MockitoExtension.class)
class CardTradeHistoryServiceImplTest {

    @BeforeEach
    void setUp() {
        // 不需要初始化Lambda缓存，因为已使用QueryWrapper
    }

    @Mock
    private CardTradeHistoryRepository cardTradeHistoryRepository;

    @Mock
    private CardTradeHistoryMapper cardTradeHistoryMapper;

    @InjectMocks
    private CardTradeHistoryServiceImpl service;

    @Test
    void testGetPriceTrendWithData() {
        // 准备测试数据
        String cardName = "Test Card";
        CardTradeHistory history1 = new CardTradeHistory();
        history1.setCardName(cardName);
        history1.setPrice(BigDecimal.valueOf(100.0));
        CardTradeHistory history2 = new CardTradeHistory();
        history2.setCardName(cardName);
        history2.setPrice(BigDecimal.valueOf(150.0));

        List<CardTradeHistory> histories = Arrays.asList(history1, history2);

        // 设置mock行为
        when(cardTradeHistoryRepository.selectList(any(QueryWrapper.class))).thenReturn(histories);

        // 调用测试方法
        Map<String, Object> result = service.getPriceTrend(cardName);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.get("code"));
        assertEquals("Success", result.get("message"));

        // 验证mock调用
        verify(cardTradeHistoryRepository, times(1)).selectList(any(QueryWrapper.class));
        verify(cardTradeHistoryMapper, never()).toDTO(any(CardTradeHistory.class));
    }

    @Test
    void testGetPriceTrendWithoutData() {
        // 准备测试数据
        String cardName = "Test Card";

        // 设置mock行为
        when(cardTradeHistoryRepository.selectList(any(QueryWrapper.class))).thenReturn(Collections.emptyList());

        // 调用测试方法
        Map<String, Object> result = service.getPriceTrend(cardName);

        // 验证结果
        assertNotNull(result);
        assertEquals(404, result.get("code"));
        assertEquals("No data found", result.get("message"));

        // 验证mock调用
        verify(cardTradeHistoryRepository, times(1)).selectList(any(QueryWrapper.class));
        verify(cardTradeHistoryMapper, never()).toDTO(any(CardTradeHistory.class));
    }

    @Test
    void testListAll() {
        // 准备测试数据
        CardTradeHistory history = new CardTradeHistory();
        CardTradeHistoryDTO dto = new CardTradeHistoryDTO();
        when(cardTradeHistoryRepository.selectList(any(QueryWrapper.class))).thenReturn(Arrays.asList(history));
        when(cardTradeHistoryMapper.toDTO(any(CardTradeHistory.class))).thenReturn(dto);

        // 调用测试方法
        List<CardTradeHistoryDTO> result = service.listAll();

        // 验证结果
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(dto, result.get(0));

        // 验证mock调用
        verify(cardTradeHistoryRepository, times(1)).selectList(any(QueryWrapper.class));
        verify(cardTradeHistoryMapper, times(1)).toDTO(any(CardTradeHistory.class));
    }

    @Test
    void testPageQuery() {
        // 准备测试数据
        int page = 1;
        int size = 10;
        CardTradeHistory history = new CardTradeHistory();
        CardTradeHistoryDTO dto = new CardTradeHistoryDTO();
        List<CardTradeHistory> histories = Arrays.asList(history);
        List<CardTradeHistoryDTO> dtos = Arrays.asList(dto);

        // 设置mock行为
        when(cardTradeHistoryRepository.selectList(any(QueryWrapper.class))).thenReturn(histories);
        when(cardTradeHistoryMapper.toDTO(any(CardTradeHistory.class))).thenReturn(dto);

        // 调用测试方法
        PageInfo<CardTradeHistoryDTO> result = service.pageQuery(page, size);

        // 验证结果
        assertNotNull(result);
        assertEquals(page, result.getPageNum());
        assertEquals(size, result.getPageSize());
        assertEquals(1L, result.getTotal());
        assertFalse(result.getList().isEmpty());
        assertEquals(dto, result.getList().get(0));

        // 验证mock调用
        verify(cardTradeHistoryRepository, times(1)).selectList(any(QueryWrapper.class));
        verify(cardTradeHistoryMapper, times(histories.size())).toDTO(any(CardTradeHistory.class));
    }
}