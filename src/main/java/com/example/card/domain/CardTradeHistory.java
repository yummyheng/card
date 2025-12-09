package com.example.card.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("card_trade_history")
public class CardTradeHistory {
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;
    @TableField("remark")
    private String remark;
    @TableField("card_name")
    private String cardName;
    @TableField("card_type")
    private String cardType;
    @TableField("price")
    private BigDecimal price;
    @TableField("score")
    private String score;
    @TableField("technology")
    private String technology;
    @TableField("limit_number")
    private String limitNumber;
    @TableField("created_at")
    private LocalDateTime createdAt;

    // Lombok generates constructors and getters/setters automatically
}