# Java 后端

## HashMap 扩容机制

JDK 8 中 HashMap 默认容量 16，负载因子 0.75。元素数超过阈值时容量翻倍，原链表拆分为高低位两条链，避免 JDK 7 头插法导致的死循环；桶内元素超过 8 且数组长度不小于 64 时转为红黑树。

关键词：HashMap, 扩容, 负载因子, 红黑树, 哈希冲突

## ConcurrentHashMap 原理

JDK 8 的 ConcurrentHashMap 放弃分段锁，改用 CAS 加 synchronized 锁单个桶头节点，读操作无锁。size 统计通过 baseCount 加 CounterCell 分段累加，避免热点竞争。

关键词：ConcurrentHashMap, 分段锁, CAS, 线程安全

## JVM 内存区域

JVM 运行时数据区包括堆、虚拟机栈、本地方法栈、程序计数器和方法区（元空间）。堆存放对象实例，是垃圾回收主要区域；方法区在 JDK 8 后由元空间实现，使用本地内存。

关键词：JVM, 堆, 栈, 元空间, 方法区

## 垃圾回收与 G1

常见回收器有 Serial、Parallel、CMS 和 G1。G1 将堆划分为多个 Region，可预测停顿时间，通过记住集和卡表处理跨 Region 引用，适合大堆和低延迟场景。

关键词：垃圾回收, G1, Region, 停顿时间, GC

## 类加载机制

类加载过程分为加载、验证、准备、解析、初始化。双亲委派模型下，类加载请求先交给父加载器，避免核心类被篡改；打破方式有线程上下文类加载器、SPI 等。

关键词：类加载, 双亲委派, ClassLoader, 初始化

## 线程池参数与拒绝策略

ThreadPoolExecutor 核心参数：核心线程数、最大线程数、空闲存活时间、工作队列、线程工厂和拒绝策略。常见拒绝策略有 AbortPolicy、CallerRunsPolicy、DiscardPolicy、DiscardOldestPolicy。

关键词：线程池, 核心线程, 队列, 拒绝策略

## synchronized 与 volatile

synchronized 保证原子性、可见性和有序性，可修饰方法或代码块；volatile 只保证可见性和有序性，不保证原子性，通过内存屏障禁止指令重排。

关键词：synchronized, volatile, 可见性, 内存屏障

## AQS 与 ReentrantLock

AQS 使用一个 volatile int state 表示同步状态，配合 CLH 双向队列管理等待线程。ReentrantLock 基于 AQS 实现可重入和公平/非公平锁，支持 Condition 条件队列。

关键词：AQS, ReentrantLock, 可重入, 公平锁

## Spring IOC 与 AOP

IOC 容器负责 Bean 的创建、依赖注入和生命周期管理；AOP 通过动态代理在方法前后织入横切逻辑，如事务、日志、权限，代理方式有 JDK 动态代理和 CGLIB。

关键词：Spring, IOC, AOP, 动态代理, Bean

## Spring Boot 自动配置

Spring Boot 通过 @SpringBootApplication 开启自动配置，加载 META-INF/spring 下的自动配置类，依据条件注解和配置文件决定是否生效，实现约定优于配置。

关键词：Spring Boot, 自动配置, Starter, 条件注解

## Spring 事务失效场景

常见失效场景：方法非 public、自调用未走代理、异常被捕获、抛出非 RuntimeException、数据库引擎不支持事务、事务传播行为设置不当。排查时检查代理是否生效。

关键词：Spring, 事务, 代理, 传播行为, 失效

## MySQL 索引与 B+ 树

InnoDB 使用 B+ 树作为索引结构，非叶子节点只存键值，叶子节点存数据并双向链表相连，适合范围查询。主键索引为聚簇索引，二级索引叶子存主键值。

关键词：MySQL, 索引, B+树, 聚簇索引, 回表

## 事务隔离级别与 MVCC

隔离级别有读未提交、读已提交、可重复读、串行化，MySQL 默认可重复读。MVCC 通过隐藏字段、undo log 和 ReadView 实现非锁定读，解决读写并发问题。

关键词：事务, 隔离级别, MVCC, ReadView, 幻读

## 慢查询优化

定位慢查询可开启慢查询日志并使用 explain 分析。优化手段：为过滤和排序字段建立合适索引、避免索引失效（函数、隐式类型转换、前导模糊）、减少回表和全表扫描、拆分大查询。

关键词：慢查询, explain, 索引失效, 回表, 优化

## Redis 缓存穿透、击穿与雪崩

穿透指查询不存在的数据，可用布隆过滤器或空值缓存；击穿指热点 key 过期瞬间大量请求落到数据库，可用互斥锁或逻辑过期；雪崩指大量 key 同时过期，可加随机过期时间。

关键词：Redis, 缓存穿透, 缓存击穿, 缓存雪崩, 布隆过滤器

## Redis 持久化

RDB 定时生成快照，恢复快但可能丢数据；AOF 记录写命令，可按 always、everysec、no 刷盘，文件更大。生产常同时开启，重启优先用 AOF 恢复。

关键词：Redis, RDB, AOF, 持久化

## 消息队列削峰与解耦

消息队列用于异步、削峰、解耦。需要关注消息丢失（生产确认、持久化、手动确认）、重复消费（幂等设计）、消息积压和顺序消费等问题。

关键词：消息队列, 削峰, 解耦, 消息丢失, 幂等

## 分布式锁的实现

常见实现有 Redis SETNX 加过期时间、Redisson 看门狗续期、数据库唯一索引、Zookeeper 临时顺序节点。需要处理锁过期、误删他人锁和可重入问题。

关键词：分布式锁, Redisson, SETNX, 看门狗, 可重入

## 接口幂等性设计

幂等方案包括唯一请求号加去重表、乐观锁版本号、状态机流转校验、Token 机制。支付、下单、消息消费等场景必须保证幂等。

关键词：幂等, 唯一索引, 乐观锁, 状态机, token

## 接口限流算法

常见限流算法有固定窗口、滑动窗口、漏桶和令牌桶。单机可用 Guava RateLimiter，分布式可用 Redis Lua 或网关限流，并配合 429 与 Retry-After。

关键词：限流, 令牌桶, 漏桶, 滑动窗口, 429

## JWT 与 Session 的区别

Session 依赖服务端存储，易于注销但扩展性差；JWT 无状态、适合分布式，但签发后难以主动失效，可通过 token 版本号或黑名单补救。JWT 载荷不要放敏感信息。

关键词：JWT, Session, 无状态, 令牌失效

## RESTful 接口设计

用名词表示资源、用 HTTP 方法表示动作，GET 查询、POST 新增、PUT 更新、DELETE 删除；用状态码表达结果，接口路径体现层级关系，统一响应体包含 code、message、data、traceId。

关键词：RESTful, HTTP 方法, 状态码, 统一响应

## TCP 三次握手与四次挥手

三次握手：客户端发 SYN，服务端回 SYN+ACK，客户端回 ACK。四次挥手因 TCP 全双工，服务端收到 FIN 后先回 ACK，处理完再发 FIN。TIME_WAIT 持续 2MSL。

关键词：TCP, 三次握手, 四次挥手, TIME_WAIT

## HTTP 状态码与缓存

常用状态码：200 成功、201 创建、400 参数错误、401 未认证、403 无权限、404 不存在、429 限流、500 服务异常。缓存控制依靠 Cache-Control、ETag、Last-Modified。

关键词：HTTP, 状态码, 缓存, ETag, 401

## 设计一个短链接服务

核心是将长链接映射为短码，可用自增 ID 转 62 进制或哈希后加盐。存储使用键值数据库，查询时重定向 302；需要考虑并发、防冲突、过期和统计点击量。

关键词：短链接, 62进制, 重定向, 哈希, 系统设计