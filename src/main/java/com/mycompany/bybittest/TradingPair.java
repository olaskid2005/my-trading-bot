/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.bybittest;

/**
 *
 * @author Ola
 */
public class TradingPair 
{
    String symbol;
    double stepSize;
    double tp;
    double sl;
    int leverage;

    public TradingPair(String symbol, double stepSize, double tp, double sl, int leverage)
    {
        this.symbol = symbol;
        this.stepSize = stepSize;
        this.tp = tp;
        this.sl = sl;
        this.leverage = leverage;
    }

    public String getSymbol()
    {
        return symbol;
    }

    public double getStepSize()
    {
        return stepSize;
    }

    public double getTp()
    {
        return tp;
    }

    public double getSl()
    {
        return sl;
    }

    public int getLeverage()
    {
        return leverage;
    }

    
}
