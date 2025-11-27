/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.bybittest;

/**
 *
 * @author Ola
 */

import com.bybit.api.client.config.BybitApiConfig;
import com.bybit.api.client.domain.CategoryType;
import com.bybit.api.client.domain.TradeOrderType;
import com.bybit.api.client.domain.trade.Side;
import com.bybit.api.client.domain.trade.request.TradeOrderRequest;
import com.bybit.api.client.service.BybitApiClientFactory;
import java.io.IOException;
import org.ta4j.core.BarSeries;
import org.ta4j.core.BaseBarSeriesBuilder;
import org.ta4j.core.num.DecimalNumFactory;
import org.ta4j.core.num.Num;
import org.ta4j.core.indicators.helpers.ClosePriceIndicator;
import org.ta4j.core.indicators.helpers.VolumeIndicator;
import org.ta4j.core.indicators.RSIIndicator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import org.ta4j.core.indicators.averages.EMAIndicator;
import org.ta4j.core.indicators.averages.SMAIndicator;

/**
 * Converted (approximation) of EliteAlgo_V28.pine -> Java using TA4J where possible.
 * Notes:
 * - This is an implementation that mirrors the original Pine logic approximately.
 * - TA4J is used for standard indicators (EMA, RSI, SMA). Custom parts (rngfilt, smoothrng,
 *   filter counters, and the "smoothedMA" triple-EMA behaviour) are implemented manually.
 * - The class follows the same structure/syntax as the example Mean_Reversion_Entry.
 */
public class EliteAlgoV28Strategy {

    KeysHolder getKeys = new KeysHolder();
    
    public void evaluate(TradingPair pair, List<Kline> klines, double riskPerTradeUsd, int duration) throws InterruptedException, IOException {
        GetMarket market = new GetMarket();
        PlaceOrder order = new PlaceOrder();

        // ensure chronological order oldest->newest for ta4j
        Collections.reverse(klines);

        BarSeries series = new BaseBarSeriesBuilder()
                .withName("EliteAlgoV28")
                .withNumFactory(DecimalNumFactory.getInstance())
                .build();

        Duration barDuration = Duration.ofMinutes(duration); // adapt if your klines have different timeframe

        // build series
        for (Kline kline : klines) {
            Instant startTime = Instant.ofEpochMilli(kline.getStartTime());
            Instant endTime = startTime.plus(barDuration);
            Num openPrice = series.numFactory().numOf(kline.getOpen());
            Num highPrice = series.numFactory().numOf(kline.getHigh());
            Num lowPrice = series.numFactory().numOf(kline.getLow());
            Num closePrice = series.numFactory().numOf(kline.getClose());
            Num volumePrice = series.numFactory().numOf(kline.getVolume());
            Num turnoverPrice = series.numFactory().numOf(kline.getTurnover());
            org.ta4j.core.Bar bar = new org.ta4j.core.BaseBar(
                    barDuration, endTime, openPrice, highPrice, lowPrice, closePrice, volumePrice, turnoverPrice, 0);
            series.addBar(bar);
        }

        int lastIndex = series.getEndIndex();
        if (lastIndex < 2) {
            System.out.println("Not enough bars to evaluate");
            return;
        }

        // ----- user-tunable parameters (taken from the Pine defaults where present) -----
        double sensitivity = 15.0; // Pine default in the script
        String agility = "Auto Pilot"; // default mapping

        // map agility string to numeric 'agil' like in the pine script
        int agil = agility.equals("Auto Pilot") ? 45
                : agility.equals("High") ? 5
                : agility.equals("Medium") ? 25
                : agility.equals("Low") ? 100
                : agility.equals("Strict") ? 200 : 315;

        // ----- TA4J indicators used where appropriate -----
        ClosePriceIndicator close = new ClosePriceIndicator(series);
        // example use of EMA(85) as seen in the Pine script
        EMAIndicator ema85 = new EMAIndicator(close, 85);

        // RSI using sensitivity as period (rounded)
        int rsiPeriod = Math.max(1, (int) Math.round(sensitivity));
        RSIIndicator rsi = new RSIIndicator(close, rsiPeriod);

        // Volume smoothing
        VolumeIndicator volume = new VolumeIndicator(series);
        SMAIndicator smaVolume = new SMAIndicator(volume, 5);

        // ----- compute custom helpers that Pine used -----
        int n = series.getBarCount();

        // 1) smoothrng(close, agil, m) -> builds smrng series (one value per bar)
        double m = (sensitivity + 12.0) / 10.0;
        double[] absDiffEma = new double[n];
        double[] smoothrng = new double[n];

        // compute absDiffEma := EMA(abs(close - close[1]), t = agil)
        // then smoothrng := EMA(absDiffEma, wper) * m  (wper = t*2 - 1)
        double[] closes = new double[n];
        for (int i = 0; i < n; i++) closes[i] = series.getBar(i).getClosePrice().doubleValue();

        // Simple EMA helper
        java.util.function.BiFunction<double[], Integer, double[]> emaSeries = (input, period) -> {
            double[] out = new double[input.length];
            double alpha = 2.0 / (period + 1.0);
            out[0] = input[0];
            for (int i = 1; i < input.length; i++) {
                out[i] = alpha * input[i] + (1 - alpha) * out[i - 1];
            }
            return out;
        };

        // compute abs differences series (abs(close - close[1]))
        double[] absDiff = new double[n];
        absDiff[0] = 0.0;
        for (int i = 1; i < n; i++) absDiff[i] = Math.abs(closes[i] - closes[i - 1]);

        int t = Math.max(1, agil);
        int wper = Math.max(1, t * 2 - 1);
        double[] absDiffEmaSeries = emaSeries.apply(absDiff, t);
        double[] absDiffEma2 = emaSeries.apply(absDiffEmaSeries, wper);
        for (int i = 0; i < n; i++) smoothrng[i] = absDiffEma2[i] * m;

        // 2) rngfilt(x, r) -> compute filt series
        double[] filt = new double[n];
        // initialization
        filt[0] = closes[0];
        for (int i = 1; i < n; i++) {
            double x = closes[i];
            double rVal = smoothrng[i];
            double prev = filt[i - 1];
            double candidate;
            if (x > prev) {
                candidate = x - rVal;
                filt[i] = (candidate < prev) ? prev : candidate;
            } else {
                candidate = x + rVal;
                filt[i] = (candidate > prev) ? prev : candidate;
            }
        }

        // 3) compute upward/downward counters
        int[] upward = new int[n];
        int[] downward = new int[n];
        upward[0] = 0;
        downward[0] = 0;
        for (int i = 1; i < n; i++) {
            if (filt[i] > filt[i - 1]) upward[i] = upward[i - 1] + 1;
            else if (filt[i] < filt[i - 1]) upward[i] = 0;
            else upward[i] = upward[i - 1];

            if (filt[i] < filt[i - 1]) downward[i] = downward[i - 1] + 1;
            else if (filt[i] > filt[i - 1]) downward[i] = 0;
            else downward[i] = downward[i - 1];
        }

        // 4) compute "smoothedMA" as triple EMA of close with given length
        int smoothLen = Math.max(1, (int) Math.round(sensitivity * 2.25));
        double[] ema1 = emaSeries.apply(closes, smoothLen);
        double[] ema2 = emaSeries.apply(ema1, smoothLen);
        double[] ema3 = emaSeries.apply(ema2, smoothLen);

        // 5) compute longCond / shortCond and CondIni
        boolean[] longCond = new boolean[n];
        boolean[] shortCond = new boolean[n];
        int[] CondIni = new int[n];

        for (int i = 1; i < n; i++) {
            // approximate the pine logic: long if close > filt and there is upward momentum
            longCond[i] = (closes[i] > filt[i]) && (upward[i] > 0);
            shortCond[i] = (closes[i] < filt[i]) && (downward[i] > 0);

            if (longCond[i]) CondIni[i] = 1;
            else if (shortCond[i]) CondIni[i] = -1;
            else CondIni[i] = CondIni[i - 1];
        }

        // prepare latest index (skip unfinished bar if necessary)
        int latestIndex = series.getEndIndex();
        org.ta4j.core.Bar latestBar = series.getBar(latestIndex);
        if (latestBar.getEndTime().isAfter(Instant.now())) {
            System.out.println("skipping uncompleted candle");
            latestIndex = latestIndex - 1;
        }

        // construct buy / sell conditions like in the Pine script
        boolean buyCond = false;
        boolean strongBuyCond = false;
        boolean sellCond = false;
        boolean strongSellCond = false;

        if (latestIndex >= 1) {
            int i = latestIndex;
            buyCond = longCond[i] && CondIni[Math.max(0, i - 1)] == -1 && ema3[i] > closes[i];
            strongBuyCond = longCond[i] && CondIni[Math.max(0, i - 1)] == -1 && ema3[i] < closes[i];
            sellCond = shortCond[i] && CondIni[Math.max(0, i - 1)] == 1 && ema3[i] < closes[i];
            strongSellCond = shortCond[i] && CondIni[Math.max(0, i - 1)] == 1 && ema3[i] > closes[i];
        }

        // Additional checks from the Pine script translated to TA4J where convenient
        boolean highVolume = false;
        if (latestIndex >= 0) {
            Num vol = volume.getValue(latestIndex);
            Num smaVol = smaVolume.getValue(latestIndex);
            highVolume = vol.isGreaterThan(smaVol);
        }
        
        
        Positions p = new Positions();
        MessengerClass message = new MessengerClass();

        // Market data to compute qty
        Tickers tickers = market.getTickers(pair.getSymbol());
        double price = tickers.getLastPrice();
        double notional = riskPerTradeUsd * pair.getLeverage();
        BigDecimal qty = roundQty(pair, BigDecimal.valueOf(notional).divide(BigDecimal.valueOf(price), 16, RoundingMode.HALF_UP));
        //System.out.println("Calculated qty: " + qty.toPlainString());
        
        
        // Execute order if entry conditions satisfied
        if ((buyCond || strongBuyCond) && highVolume) {
            String positionSide = p.getPositionInfo(pair.getSymbol());
            
            if(positionSide != null && positionSide.equalsIgnoreCase("Buy"))
            {
                System.out.println("Buy position is already open");
                message.sendMessage("Buy position is already open");
            }
            
            else
            {
                closeOppPosition(pair, Side.SELL);
                
                System.out.println("✅ Buy Signal for: " + pair.getSymbol());
                
                message.sendMessage("✅ Buy Signal for: " + pair.getSymbol());
                
                double tp = price + (pair.getTp() * price);
                double sl = price - (pair.getSl() * price);
                double tsp = (pair.getTp()/2) * price;
                order.marketOrder(pair.getSymbol(), Side.BUY, qty.toPlainString(), String.valueOf(tp), String.valueOf(sl));
                
                //set trailing stop
                p.setTrailingStop(pair.getSymbol(), String.valueOf(tsp), String.valueOf(tp));
            }
        } else if ((sellCond || strongSellCond) && highVolume) {
            String positionSide = p.getPositionInfo(pair.getSymbol());
            
            if(positionSide != null && positionSide.equalsIgnoreCase("Sell"))
            {
                System.out.println("Sell position is already open");
                
                message.sendMessage("Sell position is already open");
            }
            
            else
            {
                closeOppPosition(pair, Side.BUY);
                
                System.out.println("✅ Sell Signal for: " + pair.getSymbol());
                
                message.sendMessage("✅ Sell Signal for: " + pair.getSymbol());
                
                double tp = price - (pair.getTp() * price);
                double sl = price + (pair.getSl() * price);
                double tsp = (pair.getTp()/2) * price;
                order.marketOrder(pair.getSymbol(), Side.SELL, qty.toPlainString(), String.valueOf(tp), String.valueOf(sl));
                
                p.setTrailingStop(pair.getSymbol(), String.valueOf(tsp), String.valueOf(tp));
            
            }
        }
        else {
            System.out.println("No trade (HOLD) for: " + pair.getSymbol());
            message.sendMessage("No trade (HOLD) for: " + pair.getSymbol());
        }
    }

    private BigDecimal roundQty(TradingPair pair, BigDecimal q) {
        BigDecimal step = BigDecimal.valueOf(pair.getStepSize());
        int stepScale = Math.max(0, step.stripTrailingZeros().scale());
        BigDecimal times = q.divide(step, 0, RoundingMode.FLOOR);
        BigDecimal result = times.multiply(step);
        result = result.setScale(stepScale, RoundingMode.DOWN);
        return result;
    }
    
    
    public void closeOppPosition(TradingPair pair, Side side)
        {
            BybitApiClientFactory factory = getKeys.getFactory();
            
            var client = factory.newTradeRestClient();
            var newOrderRequest = TradeOrderRequest.builder()
                    .category(CategoryType.LINEAR)
                    .symbol(pair.getSymbol())
                    .side(side)
                    .orderType(TradeOrderType.MARKET)
                    .qty("0")
                    .reduceOnly(Boolean.TRUE)
                    .build();
            var closePosition = client.createOrder(newOrderRequest);
            System.out.println(closePosition);
        }
}
