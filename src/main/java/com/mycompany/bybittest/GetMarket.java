/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.bybittest;

import com.bybit.api.client.domain.CategoryType;
import com.bybit.api.client.domain.market.MarketInterval;
import com.bybit.api.client.domain.market.request.MarketDataRequest;
import com.bybit.api.client.service.BybitApiClientFactory;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 *
 * @author Ola
 */
public class GetMarket {
    
    public List<Kline> getKlines(String symbol, MarketInterval timeframe) 
    {
//        ZonedDateTime zdt = ZonedDateTime.of(2025, 11, 27, 12, 00, 0, 0, ZoneId.of("UTC"));
//        long endMillis = zdt.toInstant().toEpochMilli();
        
        var client = BybitApiClientFactory.newInstance().newMarketDataRestClient(); // sync client
        var marketKLineRequest = MarketDataRequest.builder()
            .category(CategoryType.LINEAR)
            .symbol(symbol)
            //.end(endMillis)
            .marketInterval(timeframe)
            .limit(1000)
            .build();

        Map<String, Object> response = (Map<String, Object>) client.getMarketLinesData(marketKLineRequest);
        Map<String, Object> result = (Map<String, Object>) response.get("result");
        List<List<Object>> klineList = (List<List<Object>>) result.get("list");

        List<Kline> klines = new ArrayList<>();
        for (List<Object> item : klineList) {
            Kline k = new Kline(
                Long.parseLong(item.get(0).toString()),    // startTime
                Double.parseDouble(item.get(1).toString()),// open
                Double.parseDouble(item.get(2).toString()),// high
                Double.parseDouble(item.get(3).toString()),// low
                Double.parseDouble(item.get(4).toString()),// close
                Double.parseDouble(item.get(5).toString()),// volume
                Double.parseDouble(item.get(6).toString()) // turnover
            );
            klines.add(k);
        }
        System.out.println("klines data fetched for " +symbol);
        System.out.println(klines);

        return klines;

    }
    
    public Tickers getTickers(String symbol)
    {
         var client = BybitApiClientFactory.newInstance().newMarketDataRestClient();
         var tickerReueqt = MarketDataRequest.builder().category(CategoryType.INVERSE).symbol(symbol).build();
         
         Map<String, Object> response = (Map<String, Object>) client.getMarketTickers(tickerReueqt);
         Map<String, Object> result = (Map<String, Object>) response.get("result");
         List<Map<String, Object>> tickersList = (List<Map<String, Object>>) result.get("list");
        Map<String, Object> ticker = tickersList.get(0);

        String pair = (String) ticker.get("symbol");
        double lastPrice = Double.parseDouble((String) ticker.get("lastPrice"));
        
        Tickers tickers = new Tickers(pair, lastPrice);

        return tickers;
    }

}
