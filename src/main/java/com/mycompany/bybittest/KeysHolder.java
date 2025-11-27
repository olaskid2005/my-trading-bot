/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.bybittest;

import com.bybit.api.client.config.BybitApiConfig;
import com.bybit.api.client.service.BybitApiClientFactory;

/**
 *
 * @author Ola
 */
public class KeysHolder
{
    BybitApiClientFactory factory;
    private static final String apiKey = System.getenv("BYBIT_API_KEY");
    private static final String secretKey = System.getenv("BYBIT_API_SECRET");
    private static final String domainType = BybitApiConfig.DEMO_TRADING_DOMAIN;
    

    public BybitApiClientFactory getFactory()
    {   
        if (apiKey == null || secretKey == null) {
        throw new RuntimeException("Environment variables not set");
    }
        
        
        factory = BybitApiClientFactory.newInstance(
                apiKey,
                secretKey,
                domainType
        );
        
        return factory;
    }
    
    
}
