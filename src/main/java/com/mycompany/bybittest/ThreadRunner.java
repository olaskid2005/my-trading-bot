/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.bybittest;

import com.bybit.api.client.domain.market.MarketInterval;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 *
 * @author Ola
 */
class ThreadRunner implements Runnable {
    private final TradingPair pair;
    private double riskPerTradeUsd;
    private volatile boolean running = true;

    ThreadRunner(TradingPair pair, double riskPerTradeUsd) 
    { 
        this.pair = pair;
        this.riskPerTradeUsd = riskPerTradeUsd;
    }

    @Override
    public void run() {
        
        GetMarket market = new GetMarket();
        
        EliteAlgoV28Strategy strategy1 = new EliteAlgoV28Strategy();
        
        
        
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        MessengerClass messenger = new MessengerClass();

        Runnable job = ()-> {
            // truncate to minutes so we never print seconds
            String time = LocalTime.now().truncatedTo(ChronoUnit.MINUTES).format(fmt);
            System.out.println(time); // prints e.g. "11:00" or "11:30"
            
            try {
                // 1) Fetch all needed market data for this pair (implement this)
                //List<Kline>kline15 = market.getKlines(pair.getSymbol(), MarketInterval.FIFTEEN_MINUTES);
                //List<Kline>kline5 = market.getKlines(pair.getSymbol(), MarketInterval.FIVE_MINUTES);
                List<Kline>kline30 = market.getKlines(pair.getSymbol(), MarketInterval.HALF_HOURLY);

                
                strategy1.evaluate(pair, kline30, riskPerTradeUsd, 30);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                running = false;
            } catch (Exception e) {
                // log error, then continue next loop
                e.printStackTrace();
                try { Thread.sleep(Duration.ofMinutes(1).toMillis()); } catch (InterruptedException ignored) {}
            }
        };

        ZonedDateTime now = ZonedDateTime.now();
        // compute next occurrence that lands on :00 or :30 with seconds/nanos zeroed
        ZonedDateTime next = now.withSecond(0).withNano(0);
        int minute = next.getMinute();
        if (minute < 30) {
            next = next.withMinute(30);
        } else {
            // minute >= 30 -> move to next hour :00
            next = next.withMinute(0).plusHours(1);
        }

        long initialDelayMillis = Duration.between(now, next).toMillis();
        long periodMillis = Duration.ofMinutes(30).toMillis();

        scheduler.scheduleAtFixedRate(job, initialDelayMillis, periodMillis, TimeUnit.MILLISECONDS);

        // optional: add shutdown hook if you want the scheduler to stop when JVM exits
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            scheduler.shutdown();
            try { if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) scheduler.shutdownNow(); }
            catch (InterruptedException ignored) { scheduler.shutdownNow(); }
        }));
        
        
    List<Kline>kline30 = market.getKlines(pair.getSymbol(), MarketInterval.HALF_HOURLY);

                
        try
        {
            strategy1.evaluate(pair, kline30, riskPerTradeUsd, 30);
        } catch (InterruptedException ex)
        {
            System.getLogger(ThreadRunner.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        } catch (IOException ex)
        {
            System.getLogger(ThreadRunner.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}