# 前端开发

## Vue 3 响应式原理

Vue 3 使用 Proxy 代理对象，读取属性时通过 track 收集依赖，修改时通过 trigger 触发更新；相比 Vue 2 的 Object.defineProperty 可以监听新增属性和数组索引变化。

关键词：Vue3, 响应式, Proxy, track, trigger

## ref 与 reactive 的区别

ref 可包裹基本类型和对象，通过 .value 访问，模板中自动解包；reactive 只能用于对象，直接访问属性。解构 reactive 会丢失响应式，可用 toRefs 处理。

关键词：ref, reactive, toRefs, 响应式

## computed 与 watch 的区别

computed 有缓存，依赖变化时才重新计算，适合派生数据；watch 用于监听变化执行副作用，支持深度监听和立即执行。能用 computed 表达的就不要用 watch。

关键词：computed, watch, 缓存, 副作用

## Vue 组件通信方式

父传子用 props，子传父用 emit 事件，跨层级用 provide/inject，全局状态用 Pinia，还可用 v-model 和模板 ref。避免滥用全局事件总线。

关键词：组件通信, props, emit, provide, inject

## Vue Router 路由守卫

全局守卫有 beforeEach、afterEach，路由独享守卫 beforeEnter，组件内守卫 onBeforeRouteLeave。常用于登录鉴权、权限校验和离开确认。

关键词：Vue Router, 路由守卫, beforeEach, 鉴权

## Pinia 状态管理

Pinia 是 Vue 3 官方状态库，使用 defineStore 定义 store，包含 state、getters、actions，支持 TypeScript，模块化且无需 mutations。适合保存用户信息、隐私设置等全局状态。

关键词：Pinia, store, state, getters, actions

## 虚拟 DOM 与 diff 算法

虚拟 DOM 用 JS 对象描述真实 DOM，数据变化后比较新旧树差异再批量更新。Vue 采用同层比较，通过 key 复用节点，减少真实 DOM 操作次数。

关键词：虚拟DOM, diff, key, 同层比较

## Vite 构建原理

开发环境基于浏览器原生 ESM 和 esbuild 预构建依赖，按需编译；生产构建使用 Rollup 打包。相比 Webpack 启动更快，配置更简洁。

关键词：Vite, ESM, esbuild, Rollup, 构建

## 浏览器渲染流程

解析 HTML 生成 DOM 树，解析 CSS 生成 CSSOM，合并为渲染树，布局计算几何信息，绘制并合成。CSS 放在 head、JS 放在底部或使用 defer 可减少阻塞。

关键词：浏览器, 渲染, DOM, CSSOM, 重排

## 重排与重绘

修改几何属性（尺寸、位置）会触发重排，仅修改颜色背景等触发重绘，重排代价更高。优化方式：批量修改样式、使用 transform 和 opacity、脱离文档流。

关键词：重排, 重绘, transform, 性能优化

## 事件循环与微任务

浏览器事件循环包含宏任务队列和微任务队列，每执行完一个宏任务就清空微任务队列。Promise.then、queueMicrotask 属于微任务，setTimeout、事件回调属于宏任务。

关键词：事件循环, 宏任务, 微任务, Promise

## 跨域与 CORS

同源策略限制协议、域名、端口不同时的请求。CORS 由服务端返回 Access-Control-Allow-Origin 等响应头放行，预检请求使用 OPTIONS；开发环境也可用 Vite 代理绕过。

关键词：跨域, CORS, 同源策略, 预检请求, 代理

## 前端鉴权与 Token 存储

登录后保存 JWT，请求拦截器统一带上 Authorization 头，遇到 401 清空令牌跳登录。Token 存 localStorage 需防 XSS，存 Cookie 需设置 HttpOnly 防脚本读取。

关键词：JWT, localStorage, 拦截器, 401, XSS

## 防抖与节流

防抖指事件触发后延迟执行，期间再次触发则重新计时，适合搜索输入；节流指固定间隔执行一次，适合滚动、拖拽和按钮防连点。

关键词：防抖, 节流, debounce, throttle

## Promise 与 async/await

Promise 有三种状态：pending、fulfilled、rejected，解决了回调地狱。async/await 是 Promise 的语法糖，配合 try/catch 处理错误，可用 Promise.all 并发请求。

关键词：Promise, async, await, 并发

## 首屏性能优化

优化手段：路由懒加载、组件按需引入、图片压缩与懒加载、开启 gzip 或 brotli、使用 CDN、减少首屏请求数、骨架屏提升感知速度。

关键词：首屏, 懒加载, 按需引入, gzip, 骨架屏

## SSE 与 WebSocket

SSE 基于 HTTP 单向服务端推送，使用 EventSource，支持自动重连但默认会重连需手动处理；WebSocket 是全双工协议，适合双向实时通信。AI 流式输出常用 SSE。

关键词：SSE, EventSource, WebSocket, 流式

## ECharts 图表接入

使用 echarts.init 绑定容器，设置 option 渲染。组件卸载时要 dispose 释放实例，窗口 resize 时调用 resize，tooltip 尽量避免 HTML 拼接以防 XSS。

关键词：ECharts, 图表, option, dispose, 雷达图

## 表单校验设计

表单校验分为必填、格式、长度和一致性校验，失焦时校验、提交时全量校验。前端校验只是体验优化，后端必须再次校验，不能依赖前端结果。

关键词：表单校验, 失焦, 后端校验, 规则

## XSS 与 CSRF

XSS 是注入恶意脚本，通过输出转义、CSP、避免 v-html 防护；CSRF 是借用用户凭证发起请求，通过 CSRF Token、SameSite Cookie 和 Referer 校验防护。

关键词：XSS, CSRF, 转义, SameSite, CSP