<template>
  <div class="landing">
    <header class="landing-nav">
      <router-link to="/" class="brand">
        <span class="brand-mark">智</span>
        <span class="brand-name">智面</span>
      </router-link>
      <nav class="nav-links">
        <a href="#features">产品能力</a>
        <a href="#workflow">使用流程</a>
      </nav>
      <div class="nav-actions">
        <router-link to="/login" class="nav-login">登录</router-link>
        <router-link to="/register" class="btn-primary">免费开始</router-link>
      </div>
    </header>

    <section class="hero">
      <div class="hero-copy">
        <span class="eyebrow">
          <el-icon><StarFilled /></el-icon>
          AI 模拟面试 · 简历诊断 · 求职闭环
        </span>
        <h1>
          把每一次面试
          <br />
          <span class="accent">练成你的底气</span>
        </h1>
        <p class="hero-desc">
          上传简历，AI 帮你解析结构化信息、匹配目标岗位、进行多轮模拟面试，并生成可授权的评估报告。先练后投，带着成绩去求职。
        </p>
        <div class="hero-actions">
          <router-link to="/register" class="btn-primary btn-lg">
            免费开始
            <el-icon><ArrowRight /></el-icon>
          </router-link>
          <router-link to="/login" class="btn-ghost btn-lg">已有账号</router-link>
        </div>
        <div class="hero-points">
          <span><el-icon><CircleCheck /></el-icon> 简历结构化</span>
          <span><el-icon><CircleCheck /></el-icon> 五维评估报告</span>
          <span><el-icon><CircleCheck /></el-icon> 隐私可控授权</span>
        </div>
      </div>

      <div class="hero-visual">
        <div class="report-card">
          <div class="report-head">
            <div>
              <span class="report-kicker">AI 模拟面试报告</span>
              <strong>Java 后端开发 · 中级</strong>
            </div>
            <div class="score-ring">
              <span>86</span>
              <small>综合分</small>
            </div>
          </div>

          <div class="dimension">
            <div class="dimension-row"><span>专业知识</span><b>88</b></div>
            <div class="bar"><i style="width: 88%"></i></div>
          </div>
          <div class="dimension">
            <div class="dimension-row"><span>表达逻辑</span><b>82</b></div>
            <div class="bar"><i style="width: 82%"></i></div>
          </div>
          <div class="dimension">
            <div class="dimension-row"><span>项目深度</span><b>90</b></div>
            <div class="bar"><i style="width: 90%"></i></div>
          </div>

          <div class="report-footer">
            <span class="pill success">已授权 2 家企业</span>
            <span class="report-date">2026-12-11</span>
          </div>
        </div>

        <div class="float-card float-card-top">
          <el-icon><DocumentChecked /></el-icon>
          <div>
            <strong>简历解析完成</strong>
            <span>完整度 78 · 良好</span>
          </div>
        </div>

        <div class="float-card float-card-bottom">
          <el-icon><Microphone /></el-icon>
          <div>
            <strong>面试官正在追问</strong>
            <span>围绕项目经历继续深挖</span>
          </div>
        </div>
      </div>
    </section>

    <section id="features" class="features">
      <div class="section-head">
        <span class="section-kicker">PRODUCT</span>
        <h2>从一份简历，到一次有准备的面试</h2>
      </div>
      <div class="feature-grid">
        <article class="feature-card">
          <span class="feature-icon"><el-icon><DocumentChecked /></el-icon></span>
          <h3>简历体检</h3>
          <p>上传 PDF / DOCX，自动抽取教育、经历、项目与技能，给出完整度评分和修改方向。</p>
        </article>
        <article class="feature-card">
          <span class="feature-icon"><el-icon><Microphone /></el-icon></span>
          <h3>AI 模拟面试</h3>
          <p>技术面、HR 面、综合面三种模式，按岗位和 JD 出题，支持多轮追问与实时流式对话。</p>
        </article>
        <article class="feature-card">
          <span class="feature-icon"><el-icon><Connection /></el-icon></span>
          <h3>求职闭环</h3>
          <p>匹配岗位、投递简历、接收邀约。评估报告由你逐份授权，隐私与主动权始终在你手里。</p>
        </article>
      </div>
    </section>

    <section id="workflow" class="workflow">
      <div class="workflow-copy">
        <span class="section-kicker">WORKFLOW</span>
        <h2>五步，完成一次有效练习</h2>
        <ol>
          <li><b>01</b><span>上传简历，等待 AI 解析</span></li>
          <li><b>02</b><span>选择目标岗位或粘贴 JD</span></li>
          <li><b>03</b><span>配置面试类型、难度与题数</span></li>
          <li><b>04</b><span>与 AI 面试官实时对话</span></li>
          <li><b>05</b><span>查看五维报告，决定授权给谁</span></li>
        </ol>
      </div>
      <div class="workflow-cta">
        <h3>准备好开始了吗？</h3>
        <p>注册即可上传第一份简历，免费体验完整流程。</p>
        <router-link to="/register" class="btn-primary btn-lg">创建账号</router-link>
      </div>
    </section>

    <footer class="landing-footer">
      <span>智面 · 面向高校求职者的 AI 模拟面试与求职平台</span>
      <span>© 2026</span>
    </footer>
  </div>
</template>

<script setup>
import {
  ArrowRight,
  CircleCheck,
  Connection,
  DocumentChecked,
  Microphone,
  StarFilled,
} from '@element-plus/icons-vue'
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.landing {
  min-height: 100vh;
  overflow: hidden;
  background:
    radial-gradient(circle at 82% 8%, rgba(139, 92, 246, 0.13), transparent 28%),
    radial-gradient(circle at 8% 30%, rgba(79, 70, 229, 0.1), transparent 26%),
    #fbfcff;
}

.landing-nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  max-width: 1180px;
  margin: 0 auto;
  padding: 26px 24px;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
}

.brand-mark {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  border-radius: 11px;
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  background: linear-gradient(135deg, $primary, #8b5cf6);
  box-shadow: $shadow-primary;
}

.brand-name {
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 0.5px;
}

.nav-links {
  display: flex;
  gap: 30px;
  color: $text-secondary;
  font-size: 14px;

  a:hover {
    color: $text-primary;
  }
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 18px;
}

.nav-login {
  color: $text-regular;
  font-size: 14px;

  &:hover {
    color: $primary;
  }
}

.btn-primary,
.btn-ghost {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 7px;
  height: 40px;
  padding: 0 20px;
  border-radius: $radius-btn;
  font-size: 14px;
  font-weight: 600;
  transition: transform 0.15s ease, box-shadow 0.15s ease, background 0.15s ease;
}

.btn-primary {
  color: #fff;
  background: $primary;
  box-shadow: 0 6px 16px rgba(79, 70, 229, 0.24);

  &:hover {
    background: $primary-dark;
    transform: translateY(-1px);
    box-shadow: 0 10px 24px rgba(79, 70, 229, 0.28);
  }
}

.btn-ghost {
  color: $text-regular;
  background: #fff;
  border: 1px solid $border;

  &:hover {
    border-color: #c7d2fe;
    color: $primary;
  }
}

.btn-lg {
  height: 48px;
  padding: 0 26px;
  font-size: 15px;
}

.hero {
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
  gap: 60px;
  align-items: center;
  max-width: 1180px;
  margin: 0 auto;
  padding: 54px 24px 80px;
}

.eyebrow {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 7px 13px;
  color: $primary;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.3px;
  background: $primary-light;
  border-radius: 999px;
}

.hero h1 {
  margin-top: 22px;
  font-size: 58px;
  font-weight: 700;
  line-height: 1.12;
  letter-spacing: -0.04em;
}

.accent {
  color: $primary;
}

.hero-desc {
  max-width: 520px;
  margin-top: 22px;
  color: $text-secondary;
  font-size: 15px;
  line-height: 1.9;
}

.hero-actions {
  display: flex;
  gap: 14px;
  margin-top: 30px;
}

.hero-points {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
  margin-top: 26px;
  color: $text-secondary;
  font-size: 13px;

  span {
    display: inline-flex;
    align-items: center;
    gap: 6px;
  }

  .el-icon {
    color: $success;
  }
}

.hero-visual {
  position: relative;
  min-height: 430px;
  padding-top: 34px;
}

.report-card {
  position: relative;
  z-index: 2;
  width: 390px;
  margin: 52px auto 0;
  padding: 24px;
  background: #fff;
  border: 1px solid rgba(226, 232, 240, 0.9);
  border-radius: 18px;
  box-shadow: 0 24px 60px rgba(30, 41, 59, 0.13);
  transform: rotate(1.5deg);
}

.report-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 18px;
  padding-bottom: 20px;
  border-bottom: 1px solid $border-light;

  strong {
    display: block;
    margin-top: 5px;
    font-size: 16px;
  }
}

.report-kicker {
  color: $text-placeholder;
  font-size: 11px;
  letter-spacing: 0.4px;
  text-transform: uppercase;
}

.score-ring {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 70px;
  height: 70px;
  color: $primary;
  background: $primary-light;
  border: 4px solid #c7d2fe;
  border-radius: 50%;

  span {
    font-size: 23px;
    font-weight: 700;
    line-height: 1;
  }

  small {
    margin-top: 3px;
    color: $text-secondary;
    font-size: 10px;
  }
}

.dimension {
  margin-top: 18px;
}

.dimension-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 7px;
  color: $text-regular;
  font-size: 12px;

  b {
    color: $text-primary;
  }
}

.bar {
  height: 7px;
  overflow: hidden;
  background: $border-light;
  border-radius: 999px;

  i {
    display: block;
    height: 100%;
    background: linear-gradient(90deg, $primary, #8b5cf6);
    border-radius: inherit;
  }
}

.report-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 22px;
  padding-top: 16px;
  border-top: 1px solid $border-light;
}

.pill {
  padding: 4px 9px;
  font-size: 11px;
  border-radius: 999px;

  &.success {
    color: #047857;
    background: #d1fae5;
  }
}

.report-date {
  color: $text-placeholder;
  font-size: 11px;
}

.float-card {
  position: absolute;
  z-index: 3;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 15px;
  background: #fff;
  border: 1px solid $border;
  border-radius: 12px;
  box-shadow: 0 14px 34px rgba(15, 23, 42, 0.12);

  .el-icon {
    padding: 8px;
    color: $primary;
    background: $primary-light;
    border-radius: 9px;
  }

  strong,
  span {
    display: block;
  }

  strong {
    font-size: 12px;
  }

  span {
    margin-top: 3px;
    color: $text-secondary;
    font-size: 11px;
  }
}

.float-card-top {
  top: 0;
  left: 6px;
}

.float-card-bottom {
  right: 8px;
  bottom: 42px;

  .el-icon {
    color: #7c3aed;
    background: #f5f3ff;
  }
}

.features {
  max-width: 1180px;
  margin: 0 auto;
  padding: 64px 24px 72px;
}

.section-head {
  text-align: center;

  h2 {
    margin-top: 10px;
    font-size: 34px;
    letter-spacing: -0.03em;
  }
}

.section-kicker {
  color: $primary;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.16em;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-top: 38px;
}

.feature-card {
  padding: 28px;
  background: #fff;
  border: 1px solid $border;
  border-radius: 16px;
  box-shadow: $shadow-card;

  h3 {
    margin-top: 18px;
    font-size: 18px;
  }

  p {
    margin-top: 10px;
    color: $text-secondary;
    font-size: 13px;
    line-height: 1.8;
  }
}

.feature-icon {
  display: grid;
  place-items: center;
  width: 44px;
  height: 44px;
  color: $primary;
  font-size: 21px;
  background: $primary-light;
  border-radius: 12px;
}

.workflow {
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  gap: 60px;
  align-items: center;
  max-width: 1180px;
  margin: 0 auto;
  padding: 40px 24px 90px;
}

.workflow-copy {
  h2 {
    margin-top: 10px;
    font-size: 34px;
    letter-spacing: -0.03em;
  }

  ol {
    margin: 30px 0 0;
    padding: 0;
    list-style: none;
  }

  li {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 14px 0;
    border-bottom: 1px solid $border;

    b {
      color: $primary;
      font-size: 12px;
      letter-spacing: 0.08em;
    }

    span {
      color: $text-regular;
      font-size: 15px;
    }
  }
}

.workflow-cta {
  padding: 36px;
  background: linear-gradient(135deg, #eef2ff, #f5f3ff);
  border: 1px solid #e0e7ff;
  border-radius: 20px;

  h3 {
    font-size: 24px;
    letter-spacing: -0.02em;
  }

  p {
    margin: 10px 0 24px;
    color: $text-secondary;
    font-size: 14px;
    line-height: 1.7;
  }
}

.landing-footer {
  display: flex;
  justify-content: space-between;
  max-width: 1180px;
  margin: 0 auto;
  padding: 24px;
  color: $text-placeholder;
  font-size: 12px;
  border-top: 1px solid $border;
}
</style>