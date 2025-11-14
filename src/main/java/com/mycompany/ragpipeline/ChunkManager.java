package com.as.ragpipeline;


import org.json.simple.JSONArray; 
import org.json.simple.JSONObject; 
import java.io.*; import java.net.*; 
import java.util.*; 

public class ChunkManager { 
private static final String BASE_URL = "https://api.jsonpowerdb.com:5567/"; 
private static final String DB_NAME = "RAG_DB"; 
private static final String COLLECTION = "chunks"; 
private static final String AUTH_TOKEN = "764066568|7385821548639787126|764067819"; 
public static List<JSONObject> createChunks(String text, int chunkSize) 
{ 
    String[] sentences = text.split("(?<=[.!?])\\s+");
    List<JSONObject> chunks = new ArrayList<>(); 
    StringBuilder sb = new StringBuilder(); 
    int index = 0; 
    for (String s : sentences) 
    { 
        sb.append(s).append(" ");
    if (sb.length() >= chunkSize) 
    { 
        JSONObject obj = new JSONObject();
        obj.put("index", index++); 
        obj.put("chunk", sb.toString().trim()); 
        chunks.add(obj); sb.setLength(0); 
    } 
    } 
    if (sb.length() > 0) 
    { 
        JSONObject obj = new JSONObject();
        obj.put("index", index); 
        obj.put("chunk", sb.toString().trim()); 
        chunks.add(obj); 
    } // Add relations (previous/next) 
    for (int i = 0; i < chunks.size(); i++) 
    { 
        JSONObject chunk = chunks.get(i);
        JSONArray related = new JSONArray(); 
        if (i > 0) related.add(i); // previous chunk 
        if (i < chunks.size() - 1) related.add(i + 2); // next chunk 
        chunk.put("relatedChunks", related); 
    } 
    return chunks; 
} 
public static void storeChunksInDB(List<JSONObject> chunks) throws Exception { 
    URL url = new URL(BASE_URL + "api/iml"); 
    HttpURLConnection conn = (HttpURLConnection) url.openConnection(); 
    conn.setRequestMethod("POST"); 
    conn.setRequestProperty("Content-Type", "application/json"); 
    conn.setRequestProperty("x-api-key", AUTH_TOKEN); 
    conn.setRequestProperty("Accept", "application/json"); 
    conn.setDoOutput(true); 
    JSONObject payload = new JSONObject(); 
    payload.put("token", AUTH_TOKEN); 
    payload.put("cmd", "PUT_ALL"); 
    payload.put("dbName", DB_NAME); 
    payload.put("rel", COLLECTION); 
    payload.put("colsAutoIndex", true); 
    payload.put("jsonStr", chunks); 
    try (OutputStream os = conn.getOutputStream()) { 
        os.write(payload.toJSONString().getBytes("UTF-8")); 
    } 
    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream())); 
    StringBuilder response = new StringBuilder(); 
    String line; 
    while ((line = br.readLine()) != null) 
        response.append(line); 
    System.out.println("Stored in DB: " + response.toString()); 
} 
public static List<JSONObject> getChunksFromDB() throws Exception { 
    URL url = new URL(BASE_URL + "api/irl/" + DB_NAME + "/" + COLLECTION); 
    HttpURLConnection conn = (HttpURLConnection) url.openConnection(); 
    conn.setRequestMethod("GET"); 
    conn.setRequestProperty("x-api-key", AUTH_TOKEN); 
    conn.setRequestProperty("Accept", "application/json"); 
    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream())); 
    StringBuilder sb = new StringBuilder(); 
    String line; 
    while ((line = br.readLine()) != null) 
        sb.append(line); 
    JSONArray arr = (JSONArray) org.json.simple.JSONValue.parse(sb.toString()); 
    List<JSONObject> chunks = new ArrayList<>(); 
    for (Object o : arr) 
        chunks.add((JSONObject) o); 
    return chunks; 
} 
}