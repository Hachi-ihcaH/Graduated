<template>
  <div class="login-page">
    <aside class="login-left">
      <div class="login-left-inner">
        <h1 class="login-title">毕业学生去向展示墙</h1>
        <p class="login-subtitle">Graduation Destinations</p>
        <p class="login-desc">
          记录每一届毕业生的去向与成长，汇聚学长学姐的升学、就业与创业故事。
          登录后可查看个人工作台、完善信息，或参与后台管理。
        </p>
        <ul class="login-features">
          <li>按毕业年份、去向类型筛选浏览</li>
          <li>查看历届毕业生去向与寄语</li>
          <li>学生可维护个人去向与致谢</li>
          <li>管理员可维护届别与审核信息</li>
        </ul>
        <p class="login-footer-text">孩子们 · 欢迎回来</p>
      </div>
    </aside>
    <main class="login-right">
      <el-card class="login-card" shadow="always">
        <template #header>
          <span>登录</span>
        </template>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="0" @submit.prevent="onSubmit">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="账号（学号）" size="large" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password @keyup.enter="onSubmit" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" :loading="loading" style="width: 100%" @click="onSubmit">
              登录
            </el-button>
          </el-form-item>
        </el-form>
        <div class="back-link">
          <router-link to="/" class="back-link-a">
            返回展示页 <span class="back-arrow">→</span>
          </router-link>
        </div>
      </el-card>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../../api/loginApi'
import { saveLogin } from '../../api/auth'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function onSubmit() {
  try {
    await formRef.value?.validate()
  } catch (e) {
    return
  }
  loading.value = true
  try {
    const res = await login(form)
    saveLogin(res)
    ElMessage.success('登录成功')
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } catch (err) {
    ElMessage.error(err.response?.data?.message || err.message || '登录失败，请检查账号密码或后端是否已启动')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.35fr 1fr;
  align-items: stretch;
  background: linear-gradient(135deg, #c7d2fe 0%, #ddd6fe 50%, #e0e7ff 100%);
}
@media (max-width: 768px) {
  .login-page { grid-template-columns: 1fr; }
  .login-left { padding: 2rem 1.5rem; min-height: auto; clip-path: none; }
}

.login-left {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 3rem 3rem 3rem 4rem;
  background: linear-gradient(160deg, #1e1b4b 0%, #312e81 40%, #3730a3 100%);
  color: #e0e7ff;
  clip-path: polygon(0 0, 100% 0, 100% 50%, 100% 100%, 0 100%);
}
.login-left-inner {
  max-width: 460px;
}
.login-title {
  font-size: 2.25rem;
  font-weight: 700;
  margin: 0 0 0.5rem;
  letter-spacing: 0.02em;
  color: #fff;
}
.login-subtitle {
  font-size: 1.1rem;
  opacity: 0.85;
  margin: 0 0 1.5rem;
  letter-spacing: 0.04em;
}
.login-desc {
  font-size: 1.0625rem;
  line-height: 1.75;
  margin: 0 0 1.5rem;
  color: #c7d2fe;
}
.login-features {
  list-style: none;
  padding: 0;
  margin: 0 0 2rem;
  font-size: 1.05rem;
  line-height: 1.9;
  color: #a5b4fc;
}
.login-features li {
  position: relative;
  padding-left: 1.25rem;
}
.login-features li::before {
  content: '·';
  position: absolute;
  left: 0;
  color: #818cf8;
  font-weight: 700;
}
.login-footer-text {
  font-size: 1rem;
  opacity: 0.9;
  color: #a5b4fc;
  margin: 0;
}
.login-right {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
  margin-left: -14%;
  background: linear-gradient(135deg, #c7d2fe 0%, #ddd6fe 50%, #e0e7ff 100%);
}
.login-card {
  width: 100%;
  max-width: 340px;
  border-radius: 12px;
}
.back-link {
  text-align: center;
  margin-top: 8px;
}
.back-link-a {
  color: #909399;
  text-decoration: none;
  font-size: 0.9rem;
  display: inline-flex;
  align-items: center;
  gap: 4px;
}
.back-link-a:hover {
  color: #6366f1;
}
.back-arrow {
  font-size: 1rem;
  font-weight: 600;
}
</style>
