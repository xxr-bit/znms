package com.zhimian.ai;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RAG 检索评测：20 条 query，统计 Hit@3（前 3 条中是否包含正确知识点）。
 */
class RagServiceTest {

    @Test
    void hitAt3() {
        RagService rag = new RagService();
        rag.init();

        System.out.println("RAG chunks=" + rag.chunkCount() + " jobs=" + rag.jobCount());
        assertTrue(rag.chunkCount() >= 100, "语料应不少于 100 条");

        List<String[]> cases = List.of(
                new String[]{"HashMap 扩容是怎么实现的", "HashMap 扩容机制"},
                new String[]{"ConcurrentHashMap 为什么线程安全", "ConcurrentHashMap 原理"},
                new String[]{"G1 垃圾回收器的特点", "垃圾回收与 G1"},
                new String[]{"Spring Boot 自动配置原理", "Spring Boot 自动配置"},
                new String[]{"MySQL 索引为什么用 B+ 树", "MySQL 索引与 B+ 树"},
                new String[]{"Redis 缓存穿透和雪崩怎么解决", "Redis 缓存穿透、击穿与雪崩"},
                new String[]{"线程池的核心参数有哪些", "线程池参数与拒绝策略"},
                new String[]{"AQS 和 ReentrantLock 的关系", "AQS 与 ReentrantLock"},
                new String[]{"Vue3 响应式原理 Proxy", "Vue 3 响应式原理"},
                new String[]{"computed 和 watch 的区别", "computed 与 watch 的区别"},
                new String[]{"浏览器的重排和重绘", "重排与重绘"},
                new String[]{"事件循环 宏任务 微任务", "事件循环与微任务"},
                new String[]{"Vite 构建原理", "Vite 构建原理"},
                new String[]{"测试用例 等价类 边界值", "测试用例设计方法"},
                new String[]{"性能测试关注哪些指标", "性能测试指标"},
                new String[]{"缺陷生命周期有哪些状态", "缺陷生命周期"},
                new String[]{"SQL 注入怎么防护", "SQL 注入"},
                new String[]{"XSS 跨站脚本怎么防护", "XSS 跨站脚本"},
                new String[]{"密码应该怎么存储 BCrypt", "密码存储最佳实践"},
                new String[]{"数据仓库分层 ODS DWD", "数据仓库分层"}
        );

        int hit = 0;
        for (String[] c : cases) {
            List<RagService.Hit> hits = rag.retrieve(c[0], null, 3);
            boolean ok = hits.stream().anyMatch(h -> h.chunk().title().equals(c[1]));
            if (ok) {
                hit++;
            }
            StringBuilder sb = new StringBuilder();
            for (RagService.Hit h : hits) {
                sb.append(h.chunk().title()).append(String.format("(%.2f) ", h.score()));
            }
            System.out.println((ok ? "HIT  " : "MISS ") + c[0] + " -> " + sb);
        }
        double rate = hit * 100.0 / cases.size();
        System.out.printf("Hit@3 = %d/%d = %.1f%%%n", hit, cases.size(), rate);
        assertTrue(rate >= 70.0, "Hit@3 应不低于 70%");
    }
}