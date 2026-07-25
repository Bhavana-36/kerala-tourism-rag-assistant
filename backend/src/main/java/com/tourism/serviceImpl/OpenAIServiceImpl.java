package com.tourism.serviceImpl;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tourism.service.OpenAIService;

import jakarta.annotation.PostConstruct;

@Service
public class OpenAIServiceImpl implements OpenAIService {

    private static final String DATA_FILE = "/AIData.txt";

    // use phi3 if llama3 gives memory issue
    private static final String MODEL_NAME = "tinyllama";//"phi3";
   // private static final String MODEL_NAME = "llama3";

    private Map<String, String> sectionMap = new HashMap<>();

    @PostConstruct
    public void init() {
        String text = readDataFile();
        text = cleanText(text);

        sectionMap = splitSections(text);

        // fallback: if === sections not found, split normal text into chunks
        if (sectionMap.isEmpty()) {
            sectionMap = splitNormalTextByDestinations(text);
        }

        System.out.println("====================================");
        System.out.println("AI DATA LOADED");
        System.out.println("TOTAL SECTIONS LOADED: " + sectionMap.size());
        System.out.println("SECTION NAMES: " + sectionMap.keySet());
        System.out.println("====================================");
    }
    public Map<String, String> splitNormalTextByDestinations(String text) {

        Map<String, String> map = new HashMap<>();

        String[] headings = {
                "Munnar", "Kovalam", "Kumarakom", "Kollam", "Thekkady",
                "Vagamon", "Kozhikode", "Kochi", "Cochin", "Wayanad",
                "Alleppey", "Alappuzha", "Kuttanad", "Kottayam",
                "Kasaragod", "Thiruvananthapuram"
        };

        for (int i = 0; i < headings.length; i++) {

            String heading = headings[i];

            int start = text.toLowerCase().indexOf(heading.toLowerCase());

            if (start == -1) continue;

            int end = text.length();

            for (String nextHeading : headings) {
                if (nextHeading.equalsIgnoreCase(heading)) continue;

                int nextIndex = text.toLowerCase().indexOf(nextHeading.toLowerCase(), start + heading.length());

                if (nextIndex != -1 && nextIndex < end) {
                    end = nextIndex;
                }
            }

            String content = text.substring(start, end).trim();

            if (content.length() > 100) {
                map.put(heading.toLowerCase(), content);
            }
        }

        return map;
    }

    @Override
    public String getResponse(String userMessage) {

        if (userMessage == null || userMessage.trim().isEmpty()) {
            return "Please ask something about Kerala tourism.";
        }
        String context = findRelevantChunk(userMessage);
        if (context == null || context.trim().isEmpty()) {
            return "Sorry, I couldn't find relevant information in the document.";
        }
        String q = userMessage.toLowerCase();
        if (q.contains("places") || q.contains("visit") || q.contains("attraction")) {
            String places = extractPart(context, "TOP PLACES TO VISIT:", "THINGS TO DO:");
            return formatTopPlaces(places);
        }
        context = filterContextByQuestion(context, userMessage);
        String prompt =
                "You are a Kerala tourism assistant.\n" +
                "Answer ONLY from the given CONTENT.\n" +
                "Give clean bullet points only.\n" +
                "Do not add extra information.\n\n" +
                "CONTENT:\n" + context + "\n\n" +
                "QUESTION:\n" + userMessage + "\n\n" +
                "ANSWER:";

        return getAIResponse(prompt);
    }
    public String formatTopPlaces(String text) {

        if (text == null || text.trim().isEmpty()) {
            return "No places found in the document.";
        }

        text = text.replace("TOP PLACES TO VISIT:", "")
                   .replace("Top Places To Visit:", "")
                   .trim();

        String[] lines = text.split("\\n");

        StringBuilder sb = new StringBuilder();
        sb.append("TOP PLACES TO VISIT:\n");

        for (String line : lines) {
            line = line.trim();

            if (line.isEmpty()) continue;

            line = line.replace("•", "")
                       .replace("-", "")
                       .trim();

            if (!line.isEmpty()) {
                sb.append("- ").append(line).append("\n");
            }
        }

        return sb.toString().trim();
    }
	/*
	 * @Override public String getResponse(String userMessage) {
	 * 
	 * if (userMessage == null || userMessage.trim().isEmpty()) { return
	 * "Please ask something about Kerala tourism."; }
	 * 
	 * String context = findRelevantChunk(userMessage); context =
	 * filterContextByQuestion(context, userMessage);
	 * 
	 * System.out.println("USER QUESTION: " + userMessage);
	 * System.out.println("SELECTED CONTEXT:\n" + context);
	 * 
	 * if (context == null || context.trim().isEmpty()) { return
	 * "Sorry, I couldn't find relevant information in the document."; }
	 * 
	 * String prompt = "You are a Kerala tourism assistant.\n" +
	 * "Answer ONLY from the given CONTENT.\n" +
	 * "Give 4 to 6 short bullet points.\n" + "Do not add extra information.\n" +
	 * "Do not use headings.\n" + "Keep words properly spaced.\n\n" + "CONTENT:\n" +
	 * context + "\n\n" + "QUESTION:\n" + userMessage + "\n\n" + "ANSWER:";
	 * 
	 * return getAIResponse(prompt); }
	 */

    public String readDataFile() {
        try {
            InputStream is = getClass().getResourceAsStream(DATA_FILE);

            if (is == null) {
                System.out.println("ERROR: AIData.txt not found in src/main/resources");
                return "";
            }

            BufferedReader br = new BufferedReader(
                    new InputStreamReader(is, StandardCharsets.UTF_8)
            );

            StringBuilder sb = new StringBuilder();
            String line;

            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }

            br.close();
            return sb.toString();

        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public String cleanText(String text) {
        if (text == null) return "";

        text = text.replace("\r", "\n");
        text = text.replaceAll("[ \\t]+", " ");
        text = text.replaceAll("\\n{3,}", "\n\n");

        return text.trim();
    }

    public Map<String, String> splitSections(String text) {

        Map<String, String> map = new HashMap<>();

        if (text == null || text.trim().isEmpty()) {
            return map;
        }

        String[] parts = text.split("(?=\\s*===)");

        for (String part : parts) {

            part = part.trim();

            if (!part.startsWith("===")) continue;

            int endIndex = part.indexOf("===", 3);

            if (endIndex == -1) continue;

            String title = part.substring(3, endIndex)
                    .trim()
                    .toLowerCase();

            String content = part.substring(endIndex + 3).trim();

            if (!title.isEmpty() && !content.isEmpty()) {
                map.put(title, content);
            }
        }

        return map;
    }

    public String findRelevantChunk(String question) {
        String q = question.toLowerCase();
        String bestTitle = "";
        String bestContent = "";
        int bestScore = 0;
        for (Map.Entry<String, String> entry : sectionMap.entrySet()) {
            String title = entry.getKey().toLowerCase();
            String content = entry.getValue().toLowerCase();
            int score = 0;
            if (q.contains(title)) {
                score += 200;}
            if (q.contains("kovalam") && title.contains("kovalam")) score += 200;
            if (q.contains("munnar") && title.contains("munnar")) score += 200;
            if (q.contains("kumarakom") && title.contains("kumarakom")) score += 200;
            if (q.contains("kollam") && title.contains("kollam")) score += 200;
            if (q.contains("kochi") && title.contains("kochi")) score += 200;
            if (q.contains("cochin") && title.contains("cochin")) score += 200;
            if (q.contains("thekkady") && title.contains("thekkady")) score += 200;
            if (q.contains("vagamon") && title.contains("vagamon")) score += 200;
            if (q.contains("wayanad") && title.contains("wayanad")) score += 200;
            if (q.contains("alleppey") && title.contains("alleppey")) score += 200;
            if (q.contains("alappuzha") && title.contains("alappuzha")) score += 200;
            if (q.contains("kozhikode") && title.contains("kozhikode")) score += 200;
            for (String word : q.split("\\s+")) {
                word = word.replaceAll("[^a-zA-Z]", "");
                if (word.length() <= 3) continue;
                if (title.contains(word)) score += 30;
                if (content.contains(word)) score += 5;}
            if (q.contains("reach") && content.contains("how to reach")) score += 50;
            if (q.contains("best time") && content.contains("best time")) score += 50;
            if (q.contains("places") && content.contains("places")) score += 50;
            if (q.contains("things") && content.contains("things to do")) score += 50;
            if (score > bestScore) {
                bestScore = score;
                bestTitle = title;
                bestContent = entry.getValue();}}
        System.out.println("BEST SCORE: " + bestScore);
        System.out.println("BEST TITLE: " + bestTitle);
        if (bestScore < 20) {
            return "";
        }
        String context = "SECTION: " + bestTitle.toUpperCase() + "\n" + bestContent;
        if (context.length() > 3500) {
            context = context.substring(0, 3500);}
        return context;
    }

    private int destinationScore(String q, String title) {

        int score = 0;

        if (q.contains("munnar") && title.contains("munnar")) score += 150;
        if (q.contains("kovalam") && title.contains("kovalam")) score += 150;
        if (q.contains("kumarakom") && title.contains("kumarakom")) score += 150;
        if (q.contains("kochi") && title.contains("kochi")) score += 150;
        if (q.contains("cochin") && title.contains("kochi")) score += 150;
        if (q.contains("kollam") && title.contains("kollam")) score += 150;
        if (q.contains("wayanad") && title.contains("wayanad")) score += 150;
        if (q.contains("thekkady") && title.contains("thekkady")) score += 150;
        if (q.contains("vagamon") && title.contains("vagamon")) score += 150;
        if (q.contains("kozhikode") && title.contains("kozhikode")) score += 150;
        if (q.contains("calicut") && title.contains("kozhikode")) score += 150;
        if (q.contains("alleppey") && title.contains("alleppey")) score += 150;
        if (q.contains("alappuzha") && title.contains("alleppey")) score += 150;
        if (q.contains("kuttanad") && title.contains("kuttanad")) score += 150;
        if (q.contains("kottayam") && title.contains("kottayam")) score += 150;
        if (q.contains("kasaragod") && title.contains("kasaragod")) score += 150;
        if (q.contains("thiruvananthapuram") && title.contains("thiruvananthapuram")) score += 150;
        if (q.contains("trivandrum") && title.contains("thiruvananthapuram")) score += 150;

        return score;
    }

    public String getAIResponse(String prompt) {

        try {
            URL url = new URL("http://localhost:11434/api/generate");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> request = new HashMap<>();
            request.put("model", MODEL_NAME);
            request.put("prompt", prompt);
            request.put("stream", false);

            String jsonInput = mapper.writeValueAsString(request);

            OutputStream os = conn.getOutputStream();
            os.write(jsonInput.getBytes(StandardCharsets.UTF_8));
            os.close();

            int responseCode = conn.getResponseCode();

            BufferedReader br;

            if (responseCode == 200) {
                br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)
                );
            } else {
                br = new BufferedReader(
                        new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8)
                );
            }

            StringBuilder response = new StringBuilder();
            String line;

            while ((line = br.readLine()) != null) {
                response.append(line.trim());
            }

            br.close();

            Map<String, Object> map = mapper.readValue(response.toString(), Map.class);

            if (map.containsKey("error")) {
                return "AI error: " + map.get("error").toString();
            }

            return fixSpacing(map.getOrDefault("response", "No response").toString());

        } catch (Exception e) {
            e.printStackTrace();
            return "AI server not running or error occurred.";
        }
    }

    public String fixSpacing(String text) {

        if (text == null) return "";

        // Add space between lowercase and uppercase
        text = text.replaceAll("([a-z])([A-Z])", "$1 $2");

        // Add space after colon
        text = text.replaceAll(":", ": ");

        // Fix bullets
        text = text.replaceAll("-", "\n- ");

        // Fix multiple spaces
        text = text.replaceAll("\\s+", " ");

        // Add line breaks for sections
        text = text.replaceAll("BEST TIME TO VISIT", "\n\nBest Time To Visit");
        text = text.replaceAll("TOP PLACES TO VISIT", "\n\nTop Places To Visit");
        text = text.replaceAll("THINGS TO DO", "\n\nThings To Do");
        text = text.replaceAll("HOW TO REACH", "\n\nHow To Reach");

        return text.trim();
    }
    public String filterContextByQuestion(String context, String question) {

        String q = question.toLowerCase();

        if (q.contains("best time") || q.contains("season") || q.contains("when")) {
            return extractPart(context, "BEST TIME TO VISIT:", "TOP PLACES TO VISIT:");
        }

        if (q.contains("places") || q.contains("visit") || q.contains("attraction")) {
            return extractPart(context, "TOP PLACES TO VISIT:", "THINGS TO DO:");
        }

        if (q.contains("things") || q.contains("activities") || q.contains("do")) {
            return extractPart(context, "THINGS TO DO:", "HOW TO REACH:");
        }

        if (q.contains("reach") || q.contains("route") || q.contains("travel")) {
            return extractPart(context, "HOW TO REACH:", "NEAREST AIRPORT:");
        }

        return context;
    }

    public String extractPart(String text, String start, String end) {

        String upper = text.toUpperCase();
        int startIndex = upper.indexOf(start);

        if (startIndex == -1) return text;

        int endIndex = upper.indexOf(end, startIndex + start.length());

        if (endIndex == -1) {
            return text.substring(startIndex).trim();
        }

        return text.substring(startIndex, endIndex).trim();
    }
}