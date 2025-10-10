package com.example.bankcards.controller.data;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.TransferResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class TransfersData {


    public static TransferRequest transferRequest = new TransferRequest(1L, 2L, new BigDecimal(100));

    public static TransferResponse transferResponse1 = new TransferResponse(
            1L, 1L, 2L, new BigDecimal(100), LocalDateTime.of(2020, 10, 10, 10, 10));

    public static TransferResponse transferResponse2 = new TransferResponse(
            2L, 2L, 1L, new BigDecimal(200), LocalDateTime.of(2021, 10, 10, 10, 10));

    public static Page<TransferResponse> pagesTransfers;

    static {
        pagesTransfers = new PageImpl<>(List.of(transferResponse1, transferResponse2));
    }
}
