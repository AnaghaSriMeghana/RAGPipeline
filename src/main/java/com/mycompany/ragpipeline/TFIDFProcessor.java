/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.as.ragpipeline;

/**
 *
 * @author dev08
 */


import java.util.*;

public class TFIDFProcessor {

    private final List<String> chunks;
    private final List<Map<String, Double>> tfidfVectors;
    private final Set<String> vocabulary;

    public TFIDFProcessor(List<String> chunks) {
        this.chunks = chunks;
        this.vocabulary = new HashSet<>();
        this.tfidfVectors = new ArrayList<>();
        buildTFIDF();
    }

    private void buildTFIDF() {
        List<Map<String, Integer>> termCounts = new ArrayList<>();
        Map<String, Integer> docFreq = new HashMap<>();

        for (String chunk : chunks) {
            Map<String, Integer> freq = new HashMap<>();
            String[] tokens = chunk.toLowerCase().split("\\W+");
            for (String token : tokens) {
                if (token.isEmpty()) continue;
                freq.put(token, freq.getOrDefault(token, 0) + 1);
            }
            for (String term : freq.keySet()) {
                docFreq.put(term, docFreq.getOrDefault(term, 0) + 1);
                vocabulary.add(term);
            }
            termCounts.add(freq);
        }

        int N = chunks.size();
        for (Map<String, Integer> freq : termCounts) {
            Map<String, Double> vector = new HashMap<>();
            for (String term : vocabulary) {
                int tf = freq.getOrDefault(term, 0);
                int df = docFreq.getOrDefault(term, 1);
                double idf = Math.log((double) N / df);
                vector.put(term, tf * idf);
            }
            tfidfVectors.add(vector);
        }
    }

    private double cosineSim(Map<String, Double> vec1, Map<String, Double> vec2) {
        double dot = 0, mag1 = 0, mag2 = 0;
        for (String term : vocabulary) {
            double v1 = vec1.getOrDefault(term, 0.0);
            double v2 = vec2.getOrDefault(term, 0.0);
            dot += v1 * v2;
            mag1 += v1 * v1;
            mag2 += v2 * v2;
        }
        return (mag1 == 0 || mag2 == 0) ? 0 : dot / (Math.sqrt(mag1) * Math.sqrt(mag2));
    }

    private Map<String, Double> queryVector(String query) {
        Map<String, Integer> freq = new HashMap<>();
        String[] tokens = query.toLowerCase().split("\\W+");
        for (String token : tokens) {
            if (token.isEmpty()) continue;
            freq.put(token, freq.getOrDefault(token, 0) + 1);
        }

        Map<String, Double> vec = new HashMap<>();
        for (String term : vocabulary) {
            int tf = freq.getOrDefault(term, 0);
            vec.put(term, (double) tf);
        }
        return vec;
    }

    public int getMostRelevantChunkIndex(String query) {
        Map<String, Double> qVec = queryVector(query);
        double maxSim = -1;
        int bestIdx = -1;
        for (int i = 0; i < tfidfVectors.size(); i++) {
            double sim = cosineSim(tfidfVectors.get(i), qVec);
            if (sim > maxSim) {
                maxSim = sim;
                bestIdx = i;
            }
        }
        return bestIdx;
    }

    public String getMostRelevantChunk(String query) {
        int idx = getMostRelevantChunkIndex(query);
        return (idx >= 0 && idx < chunks.size()) ? chunks.get(idx) : "";
    }
}
