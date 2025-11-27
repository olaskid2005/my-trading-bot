/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.bybittest;

import java.io.IOException;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 *
 * @author Ola
 */
public class MessengerClass
{
    // Replace with your bot token (from BotFather) and the target chat id
    private static final String BOT_TOKEN = "8442153673:AAG1oC4Tmr7rjSj7C0h4xxGbcP2jbtV8WqI"; // safer: set env var
    private static final String CHAT_ID   = "7421516454";   // or put the numeric id directly

//    public static void main(String[] args) throws Exception {
//        if (BOT_TOKEN == null || CHAT_ID == null) {
//            System.err.println("Set environment variables TG_BOT_TOKEN and TG_CHAT_ID");
//            System.exit(1);
//        }
//        sendMessage("Hello from Java! This is a test message.");
//    }

    public void sendMessage(String text) throws IOException {
        OkHttpClient client = new OkHttpClient();

        String baseUrl = "https://api.telegram.org/bot" + BOT_TOKEN + "/sendMessage";
        HttpUrl url = HttpUrl.parse(baseUrl).newBuilder()
                .addQueryParameter("chat_id", CHAT_ID)
                .addQueryParameter("text", text)
                .addQueryParameter("parse_mode", "HTML")
                .build();

        Request request = new Request.Builder().url(url).get().build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                System.err.println("Request failed: " + response.code() + " - " + response.body().string());
            } else {
                System.out.println("Message sent. Response: " + response.body().string());
            }
        }
    }
}
