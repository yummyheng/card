package com.example.card.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class CardTradeHistoryDTO {
    private String id;
    private String remark;
    private String cardName;
    private String cardType;
    private BigDecimal price;
    private String score;
    private String technology;
    private String limitNumber;
}