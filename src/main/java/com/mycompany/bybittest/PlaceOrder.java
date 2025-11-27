/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.bybittest;

import com.bybit.api.client.config.BybitApiConfig;
import com.bybit.api.client.domain.CategoryType;
import com.bybit.api.client.domain.TradeOrderType;
import com.bybit.api.client.domain.trade.Side;
import com.bybit.api.client.domain.trade.request.TradeOrderRequest;
import com.bybit.api.client.service.BybitApiClientFactory;
import java.io.IOException;
/**
 *
 * @author Ola
 */

public class PlaceOrder {
    
    KeysHolder getKeys = new KeysHolder();
    
    public void marketOrder(String symbol, Side side, String qty, String takeProfit, String stopLoss) throws IOException
    {
        BybitApiClientFactory factory = getKeys.getFactory();
        
        var client = factory.newTradeRestClient();
        
        var newOrderRequest1 = TradeOrderRequest.builder()
                    .category(CategoryType.LINEAR)
                    .symbol(symbol)
                    .side(side)
                    .orderType(TradeOrderType.MARKET)
                    .qty(qty)
                    //.takeProfit(takeProfit)
                    .stopLoss(stopLoss)
                    .build();
            var newOrder1 = client.createOrder(newOrderRequest1);
            System.out.println(newOrder1);
            
            MessengerClass message = new MessengerClass();
            message.sendMessage("Market Order Request output: "+ newOrder1.toString());
            
        
    }
    
}
