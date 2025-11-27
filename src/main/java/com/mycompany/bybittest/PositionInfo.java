/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.bybittest;

/**
 *
 * @author Ola
 */
public class PositionInfo
{
    private String symbol;
    private String side;

    public PositionInfo(String symbol, String side)
    {
        this.symbol = symbol;
        this.side = side;
    }

    public String getSymbol()
    {
        return symbol;
    }

    public String getSide()
    {
        return side;
    }

    @Override
    public String toString()
    {
        return "PositionInfo{" + "symbol=" + symbol + ", side=" + side + '}';
    }
    
    
}
