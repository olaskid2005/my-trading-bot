/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.bybittest;

/**
 *
 * @author Ola
 */
public class Tickers
{
    private String symbol;
    private double lastPrice;

    public Tickers(String symbol, double lastPrice)
    {
        this.symbol = symbol;
        this.lastPrice = lastPrice;
    }

    public String getSymbol()
    {
        return symbol;
    }

    public double getLastPrice()
    {
        return lastPrice;
    }

    @Override
    public String toString()
    {
        return "Tickers{" + "symbol=" + symbol + ", lastPrice=" + lastPrice + '}';
    }
    
    
}
