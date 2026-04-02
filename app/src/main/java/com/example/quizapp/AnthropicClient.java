package com.example.quizapp;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import okhttp3.*;

public class AnthropicClient {

    private static final String API_KEY = "AIzaSyBIqjXVKZHyIVPwVdW_2Ji2foZEg9xkf0c";
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-lite:generateContent?key=" + API_KEY;
    public interface QuizCallback {
        void onSuccess(List<Question> questions);
        void onError(String error);
    }

    public static void generateQuestions(String topic, QuizCallback callback) {
        OkHttpClient client = new OkHttpClient();

        String prompt = "Generate exactly 20 multiple choice quiz questions about the topic: \"" + topic + "\".\n\n" +
                "Respond ONLY with a valid JSON array. No extra text, no markdown, no explanation.\n\n" +
                "Format:\n" +
                "[\n" +
                "  {\n" +
                "    \"question\": \"Question text here?\",\n" +
                "    \"options\": [\"Option A\", \"Option B\", \"Option C\", \"Option D\"],\n" +
                "    \"correctIndex\": 0\n" +
                "  }\n" +
                "]\n\n" +
                "correctIndex is 0-based (0=A, 1=B, 2=C, 3=D). Return only the JSON array.";

        String requestBody;
        try {
            JSONObject textPart = new JSONObject();
            textPart.put("text", prompt);

            JSONArray parts = new JSONArray();
            parts.put(textPart);

            JSONObject contentItem = new JSONObject();
            contentItem.put("parts", parts);

            JSONArray contents = new JSONArray();
            contents.put(contentItem);

            JSONObject body = new JSONObject();
            body.put("contents", contents);

            requestBody = body.toString();
        } catch (Exception e) {
            callback.onError("Failed to build request: " + e.getMessage());
            return;
        }

        Request request = new Request.Builder()
                .url(API_URL)
                .post(RequestBody.create(requestBody, MediaType.get("application/json")))
                .addHeader("Content-Type", "application/json")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, java.io.IOException e) {
                callback.onError("Network error: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws java.io.IOException {
                try {
                    String responseBody = response.body().string();
                    android.util.Log.d("GeminiAPI", "Response: " + responseBody);

                    JSONObject json = new JSONObject(responseBody);

                    // Check if Gemini returned an error
                    if (json.has("error")) {
                        String errorMsg = json.getJSONObject("error").getString("message");
                        callback.onError("Gemini error: " + errorMsg);
                        return;
                    }

                    // Extract text from Gemini's response structure
                    String content = json
                            .getJSONArray("candidates")
                            .getJSONObject(0)
                            .getJSONObject("content")
                            .getJSONArray("parts")
                            .getJSONObject(0)
                            .getString("text")
                            .trim();

                    // Strip markdown code fences if Gemini adds them
                    if (content.startsWith("```")) {
                        content = content.replaceAll("```json", "").replaceAll("```", "").trim();
                    }

                    JSONArray questionsArray = new JSONArray(content);
                    List<Question> questions = new ArrayList<>();

                    for (int i = 0; i < questionsArray.length(); i++) {
                        JSONObject q = questionsArray.getJSONObject(i);
                        String questionText = q.getString("question");
                        int correctIndex = q.getInt("correctIndex");

                        JSONArray optionsArray = q.getJSONArray("options");
                        List<String> options = new ArrayList<>();
                        for (int j = 0; j < optionsArray.length(); j++) {
                            options.add(optionsArray.getString(j));
                        }

                        questions.add(new Question(questionText, options, correctIndex));
                    }

                    callback.onSuccess(questions);

                } catch (Exception e) {
                    callback.onError("Parse error: " + e.getMessage());
                }
            };
        });
    };

        };