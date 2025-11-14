package com.as.ragpipeline;


import edu.stanford.nlp.pipeline.*; 
import edu.stanford.nlp.ling.*; 
import java.util.*; 
import edu.stanford.nlp.util.CoreMap;
import java.util.stream.Collectors; 
public class KeywordExtractor { 
private static StanfordCoreNLP pipeline;
private static final Set<String> stopwords = new HashSet<>(Arrays.asList( "the","is","and","a","an","of","to","in","on","for","by","it", "this","that","from","with","as","at","be","are","or","was","were" )); 
static { // Initialize CoreNLP pipeline with tokenizer, POS, and lemma annotators 
    Properties props = new Properties(); 
    props.setProperty("annotators", "tokenize,ssplit,pos,lemma"); 
    pipeline = new StanfordCoreNLP(props); 
} 
public static List<String> extractKeywords(String text) 
{ 
    text = text.replaceAll("[^a-zA-Z0-9\\s]", " ").toLowerCase(); 
    Annotation document = new Annotation(text); 
    pipeline.annotate(document); 
    Map<String, Integer> freq = new HashMap<>(); 
    for (CoreMap sentence : document.get(CoreAnnotations.SentencesAnnotation.class)) 
    { 
        for (CoreLabel token : sentence.get(CoreAnnotations.TokensAnnotation.class)) 
        { 
            String lemma = token.get(CoreAnnotations.LemmaAnnotation.class).toLowerCase(); 
            if (!stopwords.contains(lemma) && lemma.matches("[a-zA-Z0-9]+")) { 
                freq.put(lemma, freq.getOrDefault(lemma, 0) + 1); 
            } 
        } 
    } // Sort by frequency 
    List<Map.Entry<String, Integer>> sorted = new ArrayList<>(freq.entrySet()); 
    sorted.sort((a, b) -> b.getValue() - a.getValue()); 
    return sorted.stream() .map(e -> e.getKey() + ":" + e.getValue()) .collect(Collectors.toList()); 
}
}