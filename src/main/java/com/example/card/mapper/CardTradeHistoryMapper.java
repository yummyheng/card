package com.example.card.mapper;

import com.example.card.dto.CardTradeHistoryDTO;
import com.example.card.domain.CardTradeHistory;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface CardTradeHistoryMapper {
    CardTradeHistoryMapper INSTANCE = Mappers.getMapper(CardTradeHistoryMapper.class);

    CardTradeHistoryDTO toDTO(CardTradeHistory cardTradeHistory);
}