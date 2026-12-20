# 客户端开发

## Android 生命周期

常用生命周期有 onCreate、onStart、onResume、onPause、onStop、onDestroy。onCreate 初始化界面，onResume 可见可交互，onStop 后资源可能被回收，要处理配置变更和后台恢复。

关键词：Android, 生命周期, onCreate, onResume, onDestroy

## Activity 启动模式

四种启动模式：standard 标准、singleTop 栈顶复用、singleTask 栈内复用、singleInstance 独立栈。根据页面是否允许重复实例和回退行为选择。

关键词：Activity, 启动模式, singleTask, singleTop

## Handler 消息机制

Handler 由 MessageQueue、Looper 和 Message 组成。Looper 循环从队列取消息交给 Handler 处理，主线程 Looper 在主线程执行 UI 更新，子线程需手动准备 Looper。

关键词：Handler, Looper, MessageQueue, 消息机制

## 内存泄漏排查

常见泄漏原因：静态引用 Activity、非静态内部类持有外部类、Handler 延迟消息未移除、单例持有 Context、监听器未注销。可用 LeakCanary 检测引用链。

关键词：内存泄漏, LeakCanary, Context, 引用链

## RecyclerView 优化

通过 ViewHolder 复用视图，避免在 onBindViewHolder 中创建对象和做耗时操作；使用 DiffUtil 局部刷新；图片加载使用缓存和压缩。

关键词：RecyclerView, ViewHolder, DiffUtil, 复用

## 网络框架

常见网络框架有 OkHttp、Retrofit。Retrofit 用注解定义接口，OkHttp 负责连接池、拦截器和超时重试；注意主线程不能做网络请求。

关键词：OkHttp, Retrofit, 拦截器, 连接池

## 本地数据存储

常用方式有 SharedPreferences 存键值、SQLite/Room 存结构化数据、文件存储和 DataStore。Room 提供编译期校验和数据库迁移支持。

关键词：SharedPreferences, SQLite, Room, 数据存储

## 多线程与线程池

Android 主线程不能做耗时操作，子线程不能直接更新 UI。线程池、AsyncTask（已废弃）、HandlerThread 和协程用于管理后台任务，结果通过 Handler 回到主线程。

关键词：多线程, 线程池, 协程, 主线程, UI

## iOS 内存管理 ARC

iOS 使用 ARC 自动引用计数，通过强引用、弱引用来管理对象生命周期。循环引用常见于闭包、代理和定时器，使用 weak 或 unowned 打破。

关键词：iOS, ARC, 引用计数, 循环引用, weak

## iOS 视图控制器生命周期

常见方法有 viewDidLoad、viewWillAppear、viewDidAppear、viewWillDisappear、viewDidDisappear。viewDidLoad 做初始化，视图布局在布局周期中完成。

关键词：iOS, UIViewController, 生命周期, viewDidLoad

## 组件化与模块化

把业务拆分为独立模块，通过接口和路由解耦，公共能力下沉到基础库。好处是编译更快、职责清晰、便于多人协作和单元测试。

关键词：组件化, 模块化, 解耦, 路由

## 抓包与调试

常用工具包括 Charles、Fiddler、Wireshark 和浏览器开发者工具。HTTPS 抓包需要安装并信任证书，移动端需配置代理；注意抓包数据可能包含敏感信息。

关键词：抓包, Charles, HTTPS, 证书, 调试

## 包体积优化

减少无用资源和代码、开启混淆与压缩、图片使用 WebP、移除未使用的依赖和语言资源、使用 App Bundle 或按需分包。

关键词：包体积, 混淆, 资源压缩, WebP, App Bundle

## 冷启动优化

冷启动是从点击图标到首帧显示的过程。优化手段：减少 Application 初始化任务、延迟加载、异步初始化、启动主题优化和启动埋点监控。

关键词：冷启动, 应用启动, 异步初始化, 首帧

## ANR 与卡顿

ANR 是主线程阻塞超过阈值导致的响应超时。排查主线程耗时操作、锁竞争、数据库和网络调用；卡顿分析可借助 systrace 或 Profiler。

关键词：ANR, 卡顿, 主线程, systrace, 阻塞

## 消息推送

推送方案有厂商通道和第三方推送 SDK。要处理通知权限、通知点击跳转、离线消息和到达率统计，避免过度打扰用户。

关键词：推送, 厂商通道, 通知权限, 离线消息