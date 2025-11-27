/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.bybittest;

import java.io.IOException;

/**
 *
 * @author Ola
 */
public class Main 
{
    public static void main(String[] args) throws IOException 
    {
        double riskPerTradeUsd = 1.00;
        
        
        Positions p = new Positions();
//        
//        p.setLeverage("BTCUSDT", "80");//~1%
//        p.setLeverage("ETHUSDT", "40");//~2%
//        p.setLeverage("DOGEUSDT", "40");//~2%
//        p.setLeverage("ZECUSDT", "10");//~7%
//        p.setLeverage("BNBUSDT", "40");//~2%
//        p.setLeverage("ASTERUSDT", "20");//~4%
//        p.setLeverage("ORDERUSDT", "15");//~5%
        
        
        TradingPair[] pairs = {
//                               new TradingPair("BTCUSDT", 0.001, 0.01,0.01, 80),
//                               new TradingPair("ETHUSDT", 0.01, 0.02, 0.02, 40),
//                               new TradingPair("DOGEUSDT", 1, 0.02, 0.02, 40),
//                               new TradingPair("ZECUSDT", 0.01, 0.07, 0.07, 10),
//                               new TradingPair("BNBUSDT", 0.01, 0.02, 0.02, 40),
//                               new TradingPair("ASTERUSDT", 1, 0.04, 0.04, 20),
                               new TradingPair("ORDERUSDT", 1, 0.05, 0.05, 15)
                               }; // add pairs here
        for (TradingPair pair : pairs) 
        {
            Thread t = new Thread(new ThreadRunner(pair, riskPerTradeUsd));
            t.start();
        }
    
    }
}
