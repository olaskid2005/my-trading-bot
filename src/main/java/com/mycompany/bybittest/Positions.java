/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.bybittest;

import com.bybit.api.client.config.BybitApiConfig;
import com.bybit.api.client.domain.CategoryType;
import com.bybit.api.client.domain.position.TpslMode;
import com.bybit.api.client.domain.position.request.PositionDataRequest;
import com.bybit.api.client.domain.trade.PositionIdx;
import com.bybit.api.client.service.BybitApiClientFactory;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 *
 * @author Ola
 */
public class Positions
{
    KeysHolder getKeys =  new KeysHolder();
    
    public String getPositionInfo(String symbol)
    {
        BybitApiClientFactory factory = getKeys.getFactory();

        var client = factory.newPositionRestClient();

        var request = PositionDataRequest.builder()
                .category(CategoryType.LINEAR)
                .symbol(symbol)
                .build();

        System.out.println(client.getPositionInfo(request));
        
        
        Map<String, Object> response = (Map<String, Object>) client.getPositionInfo(request);
        Map<String, Object> result = (Map<String, Object>) response.get("result");
        List<Map<String,Object>> positionInfoList = (List<Map<String,Object>>) result.get("list");
        
        List<PositionInfo> positionInfos = new ArrayList<>();
        for(Map<String,Object> item: positionInfoList){
        PositionInfo p = new PositionInfo(
                item.get("symbol").toString(),
                item.get("side").toString()
        );
            positionInfos.add(p);
        }
        String positionSide = positionInfos.get(0).getSide();
        
        if(positionSide.equalsIgnoreCase("Buy")|| positionSide.equalsIgnoreCase("Sell"))
        {
            return positionSide;
        }
        
        return null;
    }
    
    public void setTrailingStop(String symbol, String trailStopDist, String activePrice) throws IOException
    {
        
        BybitApiClientFactory factory = getKeys.getFactory();
        
        var client = factory.newPositionRestClient();
        var setTradingStopRequest = PositionDataRequest.builder().category(CategoryType.LINEAR).symbol(symbol).tpslMode(TpslMode.FULL).positionIdx(PositionIdx.ONE_WAY_MODE).trailingStop(trailStopDist).activePrice(activePrice).build();
        
        String text = String.valueOf(client.setTradingStop(setTradingStopRequest));
        
        System.out.println(text);
        
        MessengerClass message = new MessengerClass();
        
        message.sendMessage("Trailing Stop Request Output: "+ text);
        
    }
    public void setLeverage(String symbol, String leverage) throws IOException
    {
        BybitApiClientFactory factory = getKeys.getFactory();
        
        var client = factory.newPositionRestClient();
        var setLeverageRequest = PositionDataRequest.builder().category(CategoryType.LINEAR).symbol(symbol).buyLeverage(leverage).sellLeverage(leverage).build();
        
        String text = String.valueOf(client.setPositionLeverage(setLeverageRequest));
        System.out.println(text);
        
        MessengerClass message = new MessengerClass();
        message.sendMessage("Leverage set for " + symbol + " \n"+ text);
        
        
    }
}
