<template>
  <div class="student-page">
    <el-container>
      <el-header class="header">
        <span>学生档案</span>
        <div class="header-actions">
          <router-link to="/"><el-button link>返回</el-button></router-link>
          <el-button type="primary" link @click="logout">退出</el-button>
        </div>
      </el-header>
      <el-main>
        <el-card v-loading="loading" class="profile-card">
          <template #header>我的毕业去向</template>
          <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 640px">
            <el-form-item label="展示图片">
              <div class="display-photo-row">
                <div class="display-photo-wrap">
                  <img v-if="form.avatar" :src="'data:image/webp;base64,' + form.avatar" class="display-photo" alt="展示图片" />
                  <div v-else class="display-photo placeholder" :style="{ background: morandiColor(form.realName) }">展示图</div>
                </div>
                <div class="display-photo-actions">
                  <el-upload
                    :show-file-list="false"
                    accept="image/*"
                    :before-upload="beforeDisplayPhotoUpload"
                  >
                    <el-button size="small" type="primary" plain>上传展示图片</el-button>
                  </el-upload>
                  <p class="display-photo-tip">可为个人照、喜欢的宠物或任意图片，不裁剪、完整展示</p>
                </div>
              </div>
            </el-form-item>
            <el-row :gutter="20">
              <el-col :xs="24" :sm="12">
                <el-form-item label="姓名" prop="realName">
                  <el-input v-model="form.realName" placeholder="请输入姓名" />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="性别">
                  <el-select v-model="form.gender" placeholder="选填" clearable style="width: 100%">
                    <el-option label="不限" value="" />
                    <el-option label="男" value="男" />
                    <el-option label="女" value="女" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :xs="24" :sm="12">
                <el-form-item label="毕业年份" prop="gradYear">
                  <el-input-number v-model="form.gradYear" :min="2000" :max="2030" placeholder="如 2024" style="width: 100%" />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="学历">
                  <el-select v-model="form.degree" placeholder="选填" clearable style="width: 100%">
                    <el-option label="本科" value="本科" />
                    <el-option label="硕士" value="硕士" />
                    <el-option label="博士" value="博士" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :xs="24" :sm="12">
                <el-form-item label="毕业去向" prop="company">
                  <el-input v-model="form.company" placeholder="就职单位或升学学校" />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="单位性质">
                  <el-select v-model="form.companyType" placeholder="选填" clearable style="width: 100%">
                    <el-option label="升学深造" value="升学深造" />
                    <el-option label="高校" value="高校" />
                    <el-option label="事业单位" value="事业单位" />
                    <el-option label="国央企" value="国央企" />
                    <el-option label="私企" value="私企" />
                    <el-option label="创业" value="创业" />
                    <el-option label="其他" value="其他" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :xs="24" :sm="12">
                <el-form-item label="职位">
                  <el-input v-model="form.position" placeholder="职位或方向" />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="联系方式">
                  <el-input v-model="form.contact" placeholder="微信/邮箱等" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="寄语">
              <el-input v-model="form.motto" type="textarea" :rows="4" placeholder="选填，将展示在首页卡片" class="form-textarea-large" />
            </el-form-item>
            <el-form-item label="致导师" prop="message">
              <el-input v-model="form.message" type="textarea" :rows="6" placeholder="仅导师可见" class="form-textarea-large" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getMyInfo, updateMyInfo } from '../../api/studentApi'
import { getMe, updateMe } from '../../api/userApi'
import { clearAuth } from '../../api/auth'
import { compressImageToWebP, morandiColor } from '../../utils/avatarUpload'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const submitting = ref(false)
const form = reactive({
  avatar: '',
  realName: '',
  gender: '',
  gradYear: null,
  degree: '',
  company: '',
  companyType: '',
  contact: '',
  position: '',
  motto: '',
  message: ''
})
const rules = {
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const me = await getMe()
    if (me?.profile) {
      form.realName = me.profile.realName || ''
      form.gender = me.profile.gender || ''
      form.gradYear = me.profile.gradYear ?? null
      form.degree = me.profile.degree || ''
      form.company = me.profile.company || ''
      form.companyType = me.profile.companyType || ''
      form.contact = me.profile.contact || ''
      form.position = me.profile.position || ''
      form.motto = me.profile.motto || ''
      form.message = me.profile.message || ''
    }
    if (me?.avatar) form.avatar = me.avatar
  } catch (_) {
    const res = await getMyInfo()
    if (res) {
      form.realName = res.realName || ''
      form.gradYear = res.gradYear ?? null
      form.degree = res.degree || ''
      form.company = res.company || ''
      form.companyType = res.companyType || ''
      form.contact = res.contact || ''
      form.position = res.position || ''
      form.motto = res.motto || ''
      form.message = res.message || ''
    }
  } finally {
    loading.value = false
  }
}

async function beforeDisplayPhotoUpload(file) {
  const base64 = await compressImageToWebP(file)
  if (base64) form.avatar = base64
  return false
}

async function submit() {
  await formRef.value?.validate().catch(() => {})
  submitting.value = true
  try {
    await updateMe({
      avatar: form.avatar,
      profile: {
        realName: form.realName,
        gender: form.gender,
        gradYear: form.gradYear,
        degree: form.degree,
        company: form.company,
        companyType: form.companyType,
        contact: form.contact,
        position: form.position,
        motto: form.motto,
        message: form.message
      }
    })
    ElMessage.success('保存成功')
  } catch (_) {
    await updateMyInfo(form)
    ElMessage.success('保存成功')
  } finally {
    submitting.value = false
  }
}

function logout() {
  clearAuth()
  router.push('/')
}

onMounted(load)
</script>

<style scoped>
.student-page { min-height: 100vh; background: var(--m3-background); }
.header {
  display: flex; align-items: center; justify-content: space-between;
  background: var(--m3-surface); padding: 0 24px;
  box-shadow: var(--m3-elevation);
}
.header .header-actions { display: flex; align-items: center; gap: 8px; }
.el-main {
  padding: 24px;
  display: flex;
  justify-content: center;
  align-items: flex-start;
  min-height: calc(100vh - 60px);
}
.profile-card {
  width: 100%;
  max-width: 720px;
}
.display-photo-row { display: flex; align-items: flex-start; gap: 20px; margin-bottom: 24px; }
.display-photo-wrap { flex-shrink: 0; }
.display-photo {
  width: 160px;
  height: 120px;
  border-radius: 12px;
  object-fit: contain;
  background: rgba(0,0,0,0.04);
}
.display-photo.placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: #888;
}
.display-photo-actions { display: flex; flex-direction: column; gap: 8px; }
.display-photo-tip { margin: 0; font-size: 12px; color: #888; line-height: 1.4; }
.form-textarea-large :deep(textarea) {
  font-size: 15px;
  line-height: 1.6;
  min-height: 1.6em;
}
</style>
