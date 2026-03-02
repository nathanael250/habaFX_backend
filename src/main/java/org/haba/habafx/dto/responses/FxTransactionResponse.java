package org.haba.habafx.dto.responses;

import lombok.Data;
import org.haba.habafx.enums.TransactionSide;
import org.haba.habafx.enums.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class FxTransactionResponse {
    private Integer id;
    private Integer cashierId;
    private String cashierName;
    private Integer clientId;
    private String clientName;
    private Integer tradedCurrencyId;
    private String tradedCurrencyCode;
    private Integer localCurrencyId;
    private String localCurrencyCode;
    private TransactionSide side;
    private BigDecimal amountTraded;
    private BigDecimal localAmount;
    private BigDecimal rateApplied;
    private Integer exchangeRateId;
    private TransactionStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}


