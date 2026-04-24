package com.quiz;

import java.net.URI;
import java.net.http.*;
import java.util.*;
import org.json.*;

public class QuizLeaderboard {

    static final String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";
    static final String REG_NO = "RA2311003010195"; 

    public static void main(String[] args) throws Exception {

        HttpClient client = HttpClient.newHttpClient();

        Set<String> seen = new HashSet<>();
        Map<String, Integer> scores = new HashMap<>();

        System.out.println("Starting polls...\n");

        for (int poll = 0; poll <= 9; poll++) {

            String url = BASE_URL + "/quiz/messages?regNo=" + REG_NO + "&poll=" + poll;

            try {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .GET()
                        .build();

                HttpResponse<String> response = client.send(request,
                        HttpResponse.BodyHandlers.ofString());

                String responseBody = response.body();

                System.out.println("📡 Poll " + poll + " received");

                
                
                
                if (responseBody == null || !responseBody.trim().startsWith("{")) {
                    System.out.println(" Invalid response (not JSON). Skipping...");
                    continue;
                }

                JSONObject json = new JSONObject(responseBody);

                // Safety check
                if (!json.has("events")) {
                    System.out.println("No events found. Skipping...");
                    continue;
                }

                JSONArray events = json.getJSONArray("events");

                for (int i = 0; i < events.length(); i++) {

                    JSONObject event = events.getJSONObject(i);

                    String roundId = event.getString("roundId");
                    String participant = event.getString("participant");
                    int score = event.getInt("score");

                    String key = roundId + "_" + participant;

                    if (!seen.contains(key)) {
                        seen.add(key);
                        scores.merge(participant, score, Integer::sum);

                        System.out.println("   Added: " + participant +
                                " +" + score + " (" + roundId + ")");
                    } else {
                        System.out.println("   Duplicate skipped: " + key);
                    }
                }

            } catch (Exception e) {
                System.out.println(" Error in poll " + poll + ": " + e.getMessage());
            }

            
            if (poll < 9) {
                Thread.sleep(5000);
            }
        }

        //  Sort leaderboard
        List<Map.Entry<String, Integer>> leaderboard =
                new ArrayList<>(scores.entrySet());

        leaderboard.sort((a, b) -> b.getValue() - a.getValue());

        JSONArray leaderboardArray = new JSONArray();
        int totalScore = 0;

        System.out.println("\n🏆 FINAL LEADERBOARD:");

        for (Map.Entry<String, Integer> entry : leaderboard) {

            JSONObject obj = new JSONObject();
            obj.put("participant", entry.getKey());
            obj.put("totalScore", entry.getValue());

            leaderboardArray.put(obj);
            totalScore += entry.getValue();

            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }

        System.out.println(" Total Score = " + totalScore + "\n");

        // Submit leaderboard
        JSONObject submitPayload = new JSONObject();
        submitPayload.put("regNo", REG_NO);
        submitPayload.put("leaderboard", leaderboardArray);

        HttpRequest submitRequest = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/quiz/submit"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(submitPayload.toString()))
                .build();

        HttpResponse<String> submitResponse = client.send(submitRequest,
                HttpResponse.BodyHandlers.ofString());

        String submitBody = submitResponse.body();

        System.out.println(" Submit Response:");
        System.out.println(submitBody);

        //  Safe parsing
        if (submitBody != null && submitBody.trim().startsWith("{")) {
            JSONObject result = new JSONObject(submitBody);

            if (result.has("isCorrect")) {
                if (result.getBoolean("isCorrect")) {
                    System.out.println("\n SUCCESS! Leaderboard is correct!");
                } else {
                    System.out.println("\n Incorrect leaderboard.");
                }
            } else {
                System.out.println("\n Submitted successfully (no validation flag returned).");
            }
        } else {
            System.out.println("\n Invalid submit response.");
        }
    }
}