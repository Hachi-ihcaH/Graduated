<template>
  <div class="profile-page">
    <el-container>
      <el-header class="header">
        <span>个人中心</span>
        <el-button type="primary" link @click="back">返回</el-button>
      </el-header>
      <el-main>
        <el-card class="profile-card" v-loading="loading">
          <template #header>基本信息</template>
          <div class="avatar-row">
            <div class="avatar-wrap">
              <img v-if="form.avatar" :src="'data:image/webp;base64,' + form.avatar" class="my-avatar" alt="头像" />
              <div v-else class="my-avatar placeholder" :style="{ background: morandiColor(form.displayName || form.username) }">
                {{ (form.displayName || form.username || '我')[0] }}
              </div>
            </div>
            <div>
              <el-upload :show-file-list="false" accept="image/*" :before-upload="beforeAvatarUpload">
                <el-button size="small">上传头像 (4:3 WebP &lt;40KB)</el-button>
              </el-upload>
            </div>
          </div>
          <el-form v-if="isMentor" :model="form" label-width="100px" style="max-width: 520px">
            <el-form-item label="登录账号">
              <el-input v-model="form.username" disabled placeholder="仅用于登录，不可修改" />
            </el-form-item>
            <el-form-item label="展示名称">
              <el-input v-model="form.displayName" placeholder="首页显示的导师名称" />
            </el-form-item>
            <el-form-item label="首页简介">
              <el-input
                v-model="form.intro"
                type="textarea"
                :rows="4"
                maxlength="350"
                show-word-limit
                placeholder="150～350 字为宜，将展示在首页导师横幅"
              />
            </el-form-item>
          </el-form>
          <el-form label-width="100px" style="max-width: 400px">
            <el-form-item label="密码">
              <el-button type="primary" plain @click="openPwdModal">修改密码</el-button>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-main>
    </el-container>

    <!-- 修改账号与密码：旧账号/旧密码校验、新账号选填、确认新密码 -->
    <el-dialog
      v-model="pwdModalVisible"
      title="修改账号与密码"
      width="440px"
      class="pwd-modal"
      :close-on-click-modal="false"
      :close-on-press-escape="true"
      :before-close="handlePwdModalBeforeClose"
      @close="onPwdModalClose"
      @open="onPwdModalOpen"
    >
      <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px">
        <el-form-item label="当前账号" prop="oldUsername">
          <el-input
            ref="pwdInputRef"
            v-model="pwdForm.oldUsername"
            placeholder="请输入当前登录账号"
            autocomplete="username"
          />
        </el-form-item>
        <el-form-item label="当前密码" prop="oldPassword">
          <el-input
            v-model="pwdForm.oldPassword"
            type="password"
            placeholder="请输入当前密码"
            show-password
            autocomplete="current-password"
          />
        </el-form-item>
        <el-form-item label="新账号">
          <el-input
            v-model="pwdForm.newUsername"
            placeholder="不修改请留空"
            autocomplete="username"
          />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="pwdForm.newPassword"
            type="password"
            placeholder="至少 6 位"
            show-password
            autocomplete="new-password"
          />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input
            v-model="pwdForm.confirmPassword"
            type="password"
            placeholder="请再次输入新密码"
            show-password
            autocomplete="new-password"
          />
        </el-form-item>
        <div class="pwd-checklist">
          <div class="check-item" :class="{ pass: pwdForm.newPassword && pwdForm.newPassword.length >= 6 }">
            <span class="icon">{{ pwdForm.newPassword && pwdForm.newPassword.length >= 6 ? '✓' : '○' }}</span> 新密码至少 6 位
          </div>
          <div class="check-item" :class="{ pass: pwdForm.newPassword && pwdForm.newPassword === pwdForm.confirmPassword }">
            <span class="icon">{{ pwdForm.newPassword && pwdForm.newPassword === pwdForm.confirmPassword ? '✓' : '○' }}</span> 两次输入一致
          </div>
        </div>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="pwdModalVisible = false">取消</el-button>
          <el-button type="primary" :loading="pwdSubmitting" @click="submitPwd">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMe, updateMe, updateMyPassword } from '../api/userApi'
import { getRole } from '../api/auth'
import { compressImageToWebP, morandiColor } from '../utils/avatarUpload'

const router = useRouter()
const loading = ref(false)
const submitting = ref(false)
const form = reactive({
  avatar: '',
  intro: '',
  username: '',
  displayName: ''
})
const pwdModalVisible = ref(false)
const pwdFormRef = ref(null)
const pwdInputRef = ref(null)
const pwdForm = reactive({
  oldUsername: '',
  oldPassword: '',
  newUsername: '',
  newPassword: '',
  confirmPassword: ''
})
const validateConfirmPassword = (_rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的新密码不一致'))
  } else {
    callback()
  }
}
const pwdRules = {
  oldUsername: [{ required: true, message: '请输入当前账号', trigger: 'blur' }],
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '至少 6 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}
const pwdSubmitting = ref(false)

const isMentor = computed(() => getRole() === 'ROLE_ADMIN')

async function load() {
  loading.value = true
  try {
    const me = await getMe()
    if (me) {
      form.avatar = me.avatar ?? ''
      form.intro = me.intro ?? ''
      form.username = me.username ?? ''
      form.displayName = me.displayName ?? ''
    }
  } finally {
    loading.value = false
  }
}

async function beforeAvatarUpload(file) {
  const base64 = await compressImageToWebP(file)
  if (base64) form.avatar = base64
  return false
}

async function submit() {
  submitting.value = true
  try {
    const payload = {
      avatar: form.avatar ?? '',
      displayName: (form.displayName ?? '').trim(),
      intro: form.intro ?? ''
    }
    await updateMe(payload)
    ElMessage.success('保存成功')
  } finally {
    submitting.value = false
  }
}

function openPwdModal() {
  pwdForm.oldUsername = form.username || ''
  pwdForm.oldPassword = ''
  pwdForm.newUsername = ''
  pwdForm.newPassword = ''
  pwdForm.confirmPassword = ''
  pwdModalVisible.value = true
}

function onPwdModalOpen() {
  nextTick(() => {
    pwdInputRef.value?.focus()
  })
}

function onPwdModalClose() {
  pwdForm.oldUsername = ''
  pwdForm.oldPassword = ''
  pwdForm.newUsername = ''
  pwdForm.newPassword = ''
  pwdForm.confirmPassword = ''
}

function handlePwdModalBeforeClose(done) {
  const hasInput = pwdForm.oldPassword || pwdForm.newPassword || pwdForm.confirmPassword || (pwdForm.newUsername && pwdForm.newUsername.trim())
  if (hasInput) {
    ElMessageBox.confirm('当前填写未保存，确定关闭？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => done()).catch(() => {})
  } else {
    done()
  }
}

async function submitPwd() {
  try {
    await pwdFormRef.value?.validate()
  } catch {
    return
  }
  if (pwdForm.newPassword !== pwdForm.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  pwdSubmitting.value = true
  try {
    await updateMyPassword({
      oldUsername: pwdForm.oldUsername.trim(),
      oldPassword: pwdForm.oldPassword,
      newUsername: pwdForm.newUsername.trim(),
      newPassword: pwdForm.newPassword.trim()
    })
    ElMessage.success(pwdForm.newUsername.trim() ? '账号与密码已修改' : '密码已修改')
    pwdModalVisible.value = false
    await load()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || e.message || '修改失败')
  } finally {
    pwdSubmitting.value = false
  }
}

function back() {
  if (isMentor.value) router.push('/admin')
  else router.push('/student')
}

onMounted(load)
</script>

<style scoped>
.profile-page { min-height: 100vh; background: var(--m3-background); }
.header {
  display: flex; align-items: center; justify-content: space-between;
  background: var(--m3-surface); padding: 0 24px; height: 64px;
  box-shadow: var(--m3-elevation);
}
.el-main { padding: 24px; }
.avatar-row { display: flex; align-items: center; gap: 16px; margin-bottom: 20px; }
.my-avatar { width: 80px; height: 80px; border-radius: 50%; object-fit: cover; }
.my-avatar.placeholder { display: flex; align-items: center; justify-content: center; font-size: 28px; color: #5c5c5c; }
.pwd-checklist { margin: -4px 0 8px 100px; font-size: 13px; color: #666; }
.check-item { display: flex; align-items: center; gap: 6px; }
.check-item .icon { font-weight: bold; }
.check-item.pass { color: var(--el-color-success); }
</style>
