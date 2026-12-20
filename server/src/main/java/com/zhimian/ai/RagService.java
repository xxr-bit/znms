package com.zhimian.ai;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * 小规模 RAG：岗位知识库的词法检索。
 * 中文 2-gram + TF-IDF + 余弦相似度，启动时加载 classpath:kb/*.md 建内存索引。
 */
@Service
public class RagService {

    private static final Logger log = LoggerFactory.getLogger(RagService.class);
    private static final double MIN_SCORE = 0.05;

    public record Chunk(String job, String title, String body, String keywords) {
        String textForIndex() {
            return title + " " + body + " " + keywords;
        }
    }

    public record Hit(Chunk chunk, double score) {
    }

    private final List<Chunk> chunks = new ArrayList<>();
    private final List<Map<String, Double>> vectors = new ArrayList<>();
    private final Map<String, Integer> df = new LinkedHashMap<>();
    private final Map<String, Double> idf = new LinkedHashMap<>();
    private int totalChunks = 0;
    private volatile boolean initialized = false;

    @PostConstruct
    public void init() {
        if (initialized) {
            return;
        }
        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath*:kb/*.md");
            List<Resource> list = new ArrayList<>(List.of(resources));
            list.sort(Comparator.comparing(r -> r.getFilename() == null ? "" : r.getFilename()));
            for (Resource res : list) {
                String name = res.getFilename() == null ? "unknown" : res.getFilename();
                String job = name.endsWith(".md") ? name.substring(0, name.length() - 3) : name;
                String text = new String(res.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                parse(job, text);
            }
            buildIndex();
            initialized = true;
            log.info("RAG 索引已加载：{} 个岗位，{} 条知识点", jobCount(), chunks.size());
        } catch (Exception e) {
            log.warn("RAG 索引加载失败: {}", e.getMessage());
        }
    }

    public int chunkCount() {
        return chunks.size();
    }

    public int jobCount() {
        Set<String> jobs = new TreeSet<>();
        for (Chunk c : chunks) {
            jobs.add(c.job());
        }
        return jobs.size();
    }

    /**
     * 根据岗位标题 / JD 文本推断所属岗位知识库；无法判断返回 null（检索全部）。
     */
    public String detectJob(String title, String jd) {
        String s = ((title == null ? "" : title) + " " + (jd == null ? "" : jd)).toLowerCase();
        if (s.contains("java") || s.contains("spring") || s.contains("后端") || s.contains("backend")) {
            return "java-backend";
        }
        if (s.contains("前端") || s.contains("vue") || s.contains("react") || s.contains("javascript")) {
            return "frontend";
        }
        if (s.contains("算法") || s.contains("机器学习") || s.contains("深度学习") || s.contains("推荐")) {
            return "algorithm";
        }
        if (s.contains("测试") || s.contains("qa")) {
            return "testing";
        }
        if (s.contains("数据") || s.contains("数仓") || s.contains("bi")) {
            return "data";
        }
        if (s.contains("运维") || s.contains("linux") || s.contains("k8s") || s.contains("docker")) {
            return "ops";
        }
        if (s.contains("客户端") || s.contains("android") || s.contains("ios") || s.contains("移动端")) {
            return "client";
        }
        if (s.contains("安全") || s.contains("渗透") || s.contains("网络安全")) {
            return "security";
        }
        return null;
    }

    public List<Hit> retrieve(String query, String jobKey, int topK) {
        if (!initialized || query == null || query.isBlank() || chunks.isEmpty()) {
            return List.of();
        }
        Map<String, Double> qv = vectorize(query);
        if (qv.isEmpty()) {
            return List.of();
        }

        List<Hit> hits = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            Chunk c = chunks.get(i);
            if (jobKey != null && !jobKey.equals(c.job())) {
                continue;
            }
            Map<String, Double> dv = vectors.get(i);
            double dot = 0.0;
            for (Map.Entry<String, Double> e : qv.entrySet()) {
                Double d = dv.get(e.getKey());
                if (d != null) {
                    dot += e.getValue() * d;
                }
            }
            if (dot >= MIN_SCORE) {
                hits.add(new Hit(c, dot));
            }
        }
        hits.sort((a, b) -> Double.compare(b.score(), a.score()));
        return hits.size() > topK ? hits.subList(0, topK) : hits;
    }

    /**
     * 构造可拼进 prompt 的检索上下文；无命中返回空串。
     */
    public String buildContext(String jobKey, String query, int topK) {
        List<Hit> hits = retrieve(query, jobKey, topK);
        if (hits.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder("【岗位常见考察点（题库检索，仅供参考）】\n");
        for (Hit h : hits) {
            String body = h.chunk().body();
            if (body.length() > 120) {
                body = body.substring(0, 120) + "…";
            }
            sb.append("- ").append(h.chunk().title()).append("：").append(body).append('\n');
        }
        return sb.toString();
    }

    // ---------------- 索引 ----------------

    private void parse(String job, String text) {
        String[] lines = text.split("\\r?\\n");
        String title = null;
        StringBuilder body = new StringBuilder();
        StringBuilder keywords = new StringBuilder();
        boolean inKeywords = false;
        for (String line : lines) {
            String t = line.trim();
            if (t.startsWith("## ")) {
                flush(job, title, body, keywords);
                title = t.substring(3).trim();
                body.setLength(0);
                keywords.setLength(0);
                inKeywords = false;
            } else if (title != null) {
                if (t.startsWith("关键词")) {
                    inKeywords = true;
                    keywords.append(t.replaceFirst("^关键词\\s*[:：]?\\s*", ""));
                } else if (!t.isEmpty()) {
                    if (inKeywords) {
                        keywords.append(' ').append(t);
                    } else {
                        body.append(t).append(' ');
                    }
                }
            }
        }
        flush(job, title, body, keywords);
    }

    private void flush(String job, String title, StringBuilder body, StringBuilder keywords) {
        if (title == null || title.isBlank()) {
            return;
        }
        chunks.add(new Chunk(job, title.trim(), body.toString().trim(), keywords.toString().trim()));
    }

    private void buildIndex() {
        totalChunks = chunks.size();
        for (Chunk c : chunks) {
            List<String> tokens = tokenize(c.textForIndex());
            Map<String, Integer> tf = new LinkedHashMap<>();
            for (String tk : tokens) {
                tf.merge(tk, 1, Integer::sum);
            }
            for (String tk : tf.keySet()) {
                df.merge(tk, 1, Integer::sum);
            }
            Map<String, Double> raw = new LinkedHashMap<>();
            int total = Math.max(tokens.size(), 1);
            for (Map.Entry<String, Integer> e : tf.entrySet()) {
                raw.put(e.getKey(), (double) e.getValue() / total);
            }
            vectors.add(raw);
        }
        for (Map.Entry<String, Integer> e : df.entrySet()) {
            idf.put(e.getKey(), Math.log(1.0 + (double) totalChunks / (1.0 + e.getValue())));
        }
        for (int i = 0; i < vectors.size(); i++) {
            Map<String, Double> raw = vectors.get(i);
            double norm = 0.0;
            for (Map.Entry<String, Double> e : raw.entrySet()) {
                double w = e.getValue() * idf.getOrDefault(e.getKey(), 1.0);
                e.setValue(w);
                norm += w * w;
            }
            norm = Math.sqrt(norm);
            if (norm > 0) {
                for (Map.Entry<String, Double> e : raw.entrySet()) {
                    e.setValue(e.getValue() / norm);
                }
            }
        }
    }

    private Map<String, Double> vectorize(String query) {
        List<String> tokens = tokenize(query);
        Map<String, Integer> tf = new LinkedHashMap<>();
        for (String tk : tokens) {
            tf.merge(tk, 1, Integer::sum);
        }
        Map<String, Double> vec = new LinkedHashMap<>();
        double norm = 0.0;
        int total = Math.max(tokens.size(), 1);
        for (Map.Entry<String, Integer> e : tf.entrySet()) {
            double id = idf.getOrDefault(e.getKey(), 0.0);
            if (id <= 0) {
                continue;
            }
            double w = ((double) e.getValue() / total) * id;
            vec.put(e.getKey(), w);
            norm += w * w;
        }
        norm = Math.sqrt(norm);
        if (norm > 0) {
            for (Map.Entry<String, Double> e : vec.entrySet()) {
                e.setValue(e.getValue() / norm);
            }
        }
        return vec;
    }

    /**
     * 分词：中文连续片段切成 2-gram；英文与数字按词切分并转小写。
     */
    static List<String> tokenize(String text) {
        List<String> out = new ArrayList<>();
        if (text == null) {
            return out;
        }
        String s = text.toLowerCase();
        StringBuilder cjk = new StringBuilder();
        StringBuilder word = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            boolean isCjk = Character.UnicodeScript.of(ch) == Character.UnicodeScript.HAN;
            boolean isWord = (ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9');
            if (isCjk) {
                flushWord(word, out);
                cjk.append(ch);
            } else if (isWord) {
                flushCjk(cjk, out);
                word.append(ch);
            } else {
                flushCjk(cjk, out);
                flushWord(word, out);
            }
        }
        flushCjk(cjk, out);
        flushWord(word, out);
        return out;
    }

    private static void flushCjk(StringBuilder cjk, List<String> out) {
        if (cjk.length() == 0) {
            return;
        }
        String run = cjk.toString();
        if (run.length() == 1) {
            out.add(run);
        } else {
            for (int i = 0; i + 1 < run.length(); i++) {
                out.add(run.substring(i, i + 2));
            }
        }
        cjk.setLength(0);
    }

    private static void flushWord(StringBuilder word, List<String> out) {
        if (word.length() == 0) {
            return;
        }
        String w = word.toString();
        if (w.length() >= 2) {
            out.add(w);
        }
        word.setLength(0);
    }
}