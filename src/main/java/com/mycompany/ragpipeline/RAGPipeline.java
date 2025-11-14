/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.ragpipeline;

/**
 *
 * @author WIN 11
 */
import com.as.ragpipeline.ChunkManager;
import com.as.ragpipeline.KeywordExtractor;
import com.as.ragpipeline.PDFTextExtractor;
import com.as.ragpipeline.TFIDFProcessor;
import io.github.ollama4j.Ollama;
import io.github.ollama4j.models.generate.OllamaGenerateRequestBuilder;
import io.github.ollama4j.models.response.OllamaResult;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import java.util.*;
import javax.net.ssl.*;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.io.File;

public class RAGPipeline {

    public static void disableSSLCertificateChecking() throws Exception {
        TrustManager[] trustAllCerts = new TrustManager[]{
            new X509TrustManager() {
                public X509Certificate[] getAcceptedIssuers() {
                    return null;
                }

                public void checkClientTrusted(X509Certificate[] certs, String authType) {
                }

                public void checkServerTrusted(X509Certificate[] certs, String authType) {
                }
            }
        };
        SSLContext sc = SSLContext.getInstance("SSL");
        sc.init(null, trustAllCerts, new SecureRandom());
        HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
        HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);
    }

    public static void main(String[] args) throws Exception {
        disableSSLCertificateChecking();
        // Step 1: Extract text from PDF 
        String pdfPath = "C:\\Users\\WIN 11\\Downloads\\research_paper2.pdf";
        String text = PDFTextExtractor.extractTextFromPdf(pdfPath);
        if (text == null || text.isEmpty()) {
            System.err.println("❌ No text extracted from PDF!");
            return;
        }
        System.out.println("✅ Text successfully extracted from PDF.");
        System.out.println("Preview:\n" + text.substring(0, Math.min(300, text.length())) + "...\n"); // Step 2: Extract keywords using real lemmatizer 
        List<String> keywords = KeywordExtractor.extractKeywords(text);
        System.out.println("Keywords: " + keywords.subList(0, Math.min(10, keywords.size()))); // Step 3: Chunk the document 
        List<JSONObject> chunkObjects = ChunkManager.createChunks(text, 800); // adjust chunk size 
        List<String> chunks = new ArrayList<>();
        for (JSONObject obj : chunkObjects) {
            chunks.add(obj.get("chunk").toString()); // Step 4: Store chunks in JPDB with relations 
        }
        ChunkManager.storeChunksInDB(chunkObjects); // Step 5: Build TF-IDF model 
        TFIDFProcessor tfidf = new TFIDFProcessor(chunks);
        Scanner sc = new Scanner(System.in);
        System.out.println("\nAsk a question:");
        String userQuery = sc.nextLine(); // Step 6: Retrieve most relevant chunk 
        String bestChunkText = tfidf.getMostRelevantChunk(userQuery); // Step 7: Fetch related chunks for context 
        JSONObject bestChunkObj = chunkObjects.get(tfidf.getMostRelevantChunkIndex(userQuery));
        JSONArray related = (JSONArray) bestChunkObj.get("relatedChunks");
        StringBuilder context = new StringBuilder(bestChunkText);
        for (Object idxObj : related) {
            int idx = ((Number) idxObj).intValue() - 1;
// JPDB indexing 
            if (idx >= 0 && idx < chunkObjects.size()) {
                context.append("\n").append(chunkObjects.get(idx).get("chunk").toString());
            }
        }
        // Step 8: Query Ollama with context 
        Ollama ollama = new Ollama();
        String model = "Gemma3:1B";
        ollama.pullModel(model);
        ollama.setRequestTimeoutSeconds(300);
        String prompt = "Context:\n" + context.toString() + "\n\nQuestion: " + userQuery;
        OllamaResult result = ollama.generate(
                OllamaGenerateRequestBuilder.builder()
                        .withModel(model)
                        .withPrompt(prompt)
                        .build(), null);
        System.out.println("Context: " + context.toString());
        System.out.println("---------------------------------");
        System.out.println(" ");
        System.out.println("Ollama answer: " + result.getResponse());
    }
}
