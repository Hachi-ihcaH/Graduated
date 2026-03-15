<template>
  <div class="admin-page">
    <el-container>
      <el-header class="header">
        <span>导师管理后台</span>
        <div class="header-actions">
          <router-link to="/"><el-button link>返回</el-button></router-link>
          <el-button type="primary" link @click="logout">退出</el-button>
        </div>
      </el-header>
      <el-main>
        <div class="tabs-with-profile">
          <el-tabs v-model="activeTab">
          <el-tab-pane label="学生列表" name="list">
            <div class="list-wrap">
            <div class="list-toolbar">
              <div class="list-filters">
                <el-input
                  v-model="filterKeyword"
                  placeholder="搜索账号/姓名"
                  clearable
                  style="width: 180px"
                  @input="filterPage = 1"
                />
                <el-select v-model="filterYear" placeholder="毕业年份" clearable style="width: 120px" @change="filterPage = 1">
                  <el-option v-for="y in filterYearOptions" :key="y" :label="y + ' 届'" :value="y" />
                </el-select>
                <el-select v-model="filterCompanyType" placeholder="单位性质" clearable style="width: 130px" @change="filterPage = 1">
                  <el-option label="升学深造" value="升学深造" />
                  <el-option label="高校" value="高校" />
                  <el-option label="事业单位" value="事业单位" />
                  <el-option label="国央企" value="国央企" />
                  <el-option label="私企" value="私企" />
                  <el-option label="创业" value="创业" />
                  <el-option label="其他" value="其他" />
                </el-select>
                <el-button type="primary" plain @click="filterPage = 1">筛选</el-button>
                <el-button @click="resetFilters">重置</el-button>
              </div>
            </div>
            <el-table v-loading="loading" :data="students" border stripe class="admin-student-table">
              <el-table-column prop="username" label="账号" width="110" fixed="left" show-overflow-tooltip />
              <el-table-column label="姓名" width="90" show-overflow-tooltip>
                <template #default="{ row }">{{ row.profile?.realName || '—' }}</template>
              </el-table-column>
              <el-table-column label="毕业年份" width="92" align="center">
                <template #default="{ row }">{{ row.profile?.gradYear || '—' }}</template>
              </el-table-column>
              <el-table-column label="毕业去向" min-width="160" class-name="column-company" show-overflow-tooltip>
                <template #default="{ row }">{{ row.profile?.company || '—' }}</template>
              </el-table-column>
              <el-table-column label="单位性质" width="100" show-overflow-tooltip>
                <template #default="{ row }">{{ row.profile?.companyType || '—' }}</template>
              </el-table-column>
              <el-table-column label="可见" width="72" align="center">
                <template #default="{ row }">
                  <el-tag v-if="row.profile?.isVisible" type="success">是</el-tag>
                  <el-tag v-else type="info">否</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="240" fixed="right">
                <template #default="{ row }">
                  <el-button type="primary" link size="small" @click="openEdit(row)">编辑</el-button>
                  <el-button type="warning" link size="small" @click="openResetPwd(row)">重置密码</el-button>
                  <el-button v-if="row.profile?.id" type="info" link size="small" @click="toggleVisible(row)">
                    {{ row.profile?.isVisible ? '隐藏' : '公开' }}
                  </el-button>
                  <el-button type="danger" link size="small" @click="doDelete(row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            <div class="list-pagination">
              <el-pagination
                v-model:current-page="filterPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50]"
                :total="totalElements"
                layout="total, sizes, prev, pager, next"
              />
            </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="新增学生" name="add">
            <div class="add-student-wrap">
              <el-card class="add-card" header="单个新增">
                <el-form ref="addFormRef" :model="addForm" :rules="addRules" label-width="100px">
                  <el-form-item label="账号(学号)" prop="username">
                    <el-input v-model="addForm.username" placeholder="登录账号" />
                  </el-form-item>
                  <el-form-item label="初始密码" prop="password">
                    <el-input v-model="addForm.password" type="password" placeholder="至少6位" show-password />
                  </el-form-item>
                  <el-form-item label="姓名" prop="realName">
                    <el-input v-model="addForm.realName" placeholder="选填" />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" :loading="addSubmitting" @click="submitAdd">添加</el-button>
                  </el-form-item>
                </el-form>
              </el-card>
              <el-card class="add-card batch-card" shadow="hover">
                <template #header>
                  <span class="batch-card-title">批量新增</span>
                </template>
                <p class="batch-hint-one">每行：<strong>账号 密码 姓名</strong>（空格分隔，姓名选填；仅填账号则用统一密码）</p>
                <el-form label-width="100px" class="batch-form">
                  <el-form-item label="统一密码">
                    <el-input v-model="batchDefaultPassword" type="password" placeholder="未填密码时使用" show-password />
                  </el-form-item>
                  <el-form-item label="批量列表">
                    <el-input v-model="batchText" type="textarea" :rows="6" placeholder="2021001 123456 张三" class="batch-textarea" />
                  </el-form-item>
                  <el-form-item class="batch-actions">
                    <el-button type="primary" :loading="batchSubmitting" @click="submitBatch">批量添加</el-button>
                  </el-form-item>
                </el-form>
              </el-card>
            </div>
          </el-tab-pane>
          <el-tab-pane label="个人中心" name="profile">
            <div class="profile-tab-pane" v-loading="profileLoading">
              <el-card class="profile-card-inline" shadow="never">
                <template #header>基本信息</template>
                <div class="avatar-row">
                  <div class="avatar-wrap">
                    <img v-if="profileForm.avatar" :src="'data:image/webp;base64,' + profileForm.avatar" class="my-avatar" alt="头像" />
                    <div v-else class="my-avatar placeholder" :style="{ background: morandiColor(profileForm.displayName || profileForm.username) }">
                      {{ (profileForm.displayName || profileForm.username || '我')[0] }}
                    </div>
                  </div>
                  <div>
                    <el-upload :show-file-list="false" accept="image/*" :before-upload="beforeProfileAvatarUpload">
                      <el-button size="small">上传头像 (4:3 WebP &lt;40KB)</el-button>
                    </el-upload>
                  </div>
                </div>
                <el-form :model="profileForm" label-width="100px" style="max-width: 520px">
                  <el-form-item label="登录账号">
                    <el-input v-model="profileForm.username" disabled placeholder="仅用于登录，不可修改" />
                  </el-form-item>
                  <el-form-item label="展示名称">
                    <el-input v-model="profileForm.displayName" placeholder="首页显示的导师名称" />
                  </el-form-item>
                  <el-form-item label="首页简介">
                    <el-input
                      v-model="profileForm.intro"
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
                    <el-button type="primary" plain @click="openProfilePwdModal">修改密码</el-button>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" :loading="profileSubmitting" @click="submitProfile">保存</el-button>
                  </el-form-item>
                </el-form>
              </el-card>
            </div>
          </el-tab-pane>
        </el-tabs>
        </div>

        <el-dialog v-model="editVisible" title="编辑档案" width="500px">
          <el-form ref="editFormRef" :model="editForm" label-width="100px">
            <el-form-item label="姓名"><el-input v-model="editForm.realName" /></el-form-item>
            <el-form-item label="性别">
              <el-radio-group v-model="editForm.gender">
                <el-radio label="">不限</el-radio>
                <el-radio label="男">男</el-radio>
                <el-radio label="女">女</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="毕业年份"><el-input-number v-model="editForm.gradYear" :min="2000" :max="2030" style="width: 100%" /></el-form-item>
            <el-form-item label="学历">
              <el-select v-model="editForm.degree" placeholder="选填" clearable style="width: 100%">
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
              </el-select>
            </el-form-item>
            <el-form-item label="毕业去向"><el-input v-model="editForm.company" placeholder="就职单位或升学学校" /></el-form-item>
            <el-form-item label="单位性质">
              <el-select v-model="editForm.companyType" placeholder="选填" clearable style="width: 100%">
                <el-option label="升学深造" value="升学深造" />
                <el-option label="高校" value="高校" />
                <el-option label="事业单位" value="事业单位" />
                <el-option label="国央企" value="国央企" />
                <el-option label="私企" value="私企" />
                <el-option label="创业" value="创业" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
            <el-form-item label="职位"><el-input v-model="editForm.position" placeholder="职位或方向" /></el-form-item>
            <el-form-item label="联系方式"><el-input v-model="editForm.contact" /></el-form-item>
            <el-form-item label="寄语"><el-input v-model="editForm.motto" type="textarea" :rows="2" placeholder="选填" /></el-form-item>
            <el-form-item label="致恒哥"><el-input v-model="editForm.message" type="textarea" :rows="3" placeholder="仅导师可见" /></el-form-item>
            <el-form-item label="公开可见"><el-switch v-model="editForm.isVisible" /></el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="editVisible = false">取消</el-button>
            <el-button type="primary" :loading="editSubmitting" @click="saveEdit">保存</el-button>
          </template>
        </el-dialog>

        <el-dialog v-model="pwdVisible" title="重置密码" width="400px">
          <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="80px">
            <el-form-item label="新密码" prop="password">
              <el-input v-model="pwdForm.password" type="password" show-password />
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="pwdVisible = false">取消</el-button>
            <el-button type="primary" :loading="pwdSubmitting" @click="savePwd">确定</el-button>
          </template>
        </el-dialog>

        <el-dialog
          v-model="profilePwdVisible"
          title="修改账号与密码"
          width="440px"
          :close-on-click-modal="false"
          :before-close="handleProfilePwdBeforeClose"
          @close="onProfilePwdClose"
          @open="onProfilePwdOpen"
        >
          <el-form ref="profilePwdFormRef" :model="profilePwdForm" :rules="profilePwdRules" label-width="100px">
            <el-form-item label="当前账号" prop="oldUsername">
              <el-input ref="profilePwdInputRef" v-model="profilePwdForm.oldUsername" placeholder="请输入当前登录账号" autocomplete="username" />
            </el-form-item>
            <el-form-item label="当前密码" prop="oldPassword">
              <el-input v-model="profilePwdForm.oldPassword" type="password" placeholder="请输入当前密码" show-password autocomplete="current-password" />
            </el-form-item>
            <el-form-item label="新账号">
              <el-input v-model="profilePwdForm.newUsername" placeholder="不修改请留空" autocomplete="username" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="profilePwdForm.newPassword" type="password" placeholder="至少 6 位" show-password autocomplete="new-password" />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input v-model="profilePwdForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password autocomplete="new-password" />
            </el-form-item>
            <div class="pwd-checklist">
              <div class="check-item" :class="{ pass: profilePwdForm.newPassword && profilePwdForm.newPassword.length >= 6 }">
                <span class="icon">{{ profilePwdForm.newPassword && profilePwdForm.newPassword.length >= 6 ? '✓' : '○' }}</span> 新密码至少 6 位
              </div>
              <div class="check-item" :class="{ pass: profilePwdForm.newPassword && profilePwdForm.newPassword === profilePwdForm.confirmPassword }">
                <span class="icon">{{ profilePwdForm.newPassword && profilePwdForm.newPassword === profilePwdForm.confirmPassword ? '✓' : '○' }}</span> 两次输入一致
              </div>
            </div>
          </el-form>
          <template #footer>
            <el-button @click="profilePwdVisible = false">取消</el-button>
            <el-button type="primary" :loading="profilePwdSubmitting" @click="submitProfilePwd">确定</el-button>
          </template>
        </el-dialog>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAdminAll,
  getStudentPage,
  createStudent,
  batchCreateStudents,
  resetPassword,
  deleteStudent,
  createProfile,
  updateProfile,
  toggleVisible as apiToggleVisible
} from '../../api/adminApi'
import { getMe, updateMe, updateMyPassword } from '../../api/userApi'
import { clearAuth } from '../../api/auth'
import { compressImageToWebP, morandiColor } from '../../utils/avatarUpload'

const router = useRouter()
const route = useRoute()
const activeTab = ref('list')
const loading = ref(false)
/** 当前页列表（后端分页返回的 content） */
const students = ref([])
/** 符合筛选条件的总条数（后端返回的 totalElements） */
const totalElements = ref(0)
const filterKeyword = ref('')
const filterYear = ref(null)
const filterCompanyType = ref('')
const filterPage = ref(1)
const pageSize = ref(10)
/** 仅用于生成年份下拉选项，首次加载一次 */
const filterOptionsSource = ref([])

const filterYearOptions = computed(() => {
  const set = new Set()
  filterOptionsSource.value.forEach(s => {
    const y = s.profile?.gradYear
    if (y != null && y !== '') set.add(Number(y))
  })
  return Array.from(set).sort((a, b) => b - a)
})

function resetFilters() {
  filterKeyword.value = ''
  filterYear.value = null
  filterCompanyType.value = ''
  filterPage.value = 1
}
const addFormRef = ref(null)
const addForm = reactive({ username: '', password: '', realName: '' })
const addRules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, min: 6, message: '至少6位', trigger: 'blur' }]
}
const addSubmitting = ref(false)

const batchText = ref('')
const batchDefaultPassword = ref('123456')
const batchSubmitting = ref(false)

function parseBatchLines() {
  const raw = (batchText.value || '').trim()
  if (!raw) return []
  const defaultPwd = (batchDefaultPassword.value || '').trim() || '123456'
  const lines = raw.split(/\r?\n/).map(s => s.trim()).filter(Boolean)
  return lines.map(line => {
    const parts = line.split(/[\s\t]+/)
    const username = (parts[0] || '').trim()
    const password = parts.length >= 2 ? (parts[1] || '').trim() : defaultPwd
    const realName = parts.length >= 3 ? (parts.slice(2).join(' ')).trim() : ''
    return { username, password, realName }
  }).filter(item => item.username)
}

async function submitBatch() {
  const list = parseBatchLines()
  if (list.length === 0) {
    ElMessage.warning('请填写至少一行有效内容（每行含账号）')
    return
  }
  if ((batchDefaultPassword.value || '').trim().length > 0 && (batchDefaultPassword.value || '').trim().length < 6) {
    ElMessage.warning('统一密码至少6位')
    return
  }
  for (const item of list) {
    if ((item.password || '').length < 6) {
      ElMessage.warning(`账号 ${item.username} 的密码至少6位`)
      return
    }
  }
  batchSubmitting.value = true
  try {
    const res = await batchCreateStudents({
      defaultPassword: (batchDefaultPassword.value || '').trim() || '123456',
      items: list.map(item => ({
        username: item.username,
        password: item.password || undefined,
        realName: item.realName || undefined
      }))
    })
    if (res.successCount > 0) {
      ElMessage.success(`成功 ${res.successCount} 个${res.failCount > 0 ? `，失败 ${res.failCount} 个` : ''}`)
      loadStudents()
      if (res.failCount === 0) batchText.value = ''
    }
    if (res.failCount > 0 && res.errors && res.errors.length) {
      ElMessage.error(res.errors.slice(0, 3).map(e => `${e.username}: ${e.message}`).join('；') + (res.errors.length > 3 ? ' …' : ''))
    }
  } catch (e) {
    ElMessage.error(e.response?.data?.message || e.message || '批量添加失败')
  } finally {
    batchSubmitting.value = false
  }
}

const editVisible = ref(false)
const editFormRef = ref(null)
const editForm = reactive({
  id: null,
  userId: null,
  realName: '',
  gender: '',
  gradYear: null,
  degree: '',
  company: '',
  companyType: '',
  contact: '',
  position: '',
  motto: '',
  message: '',
  isVisible: true
})
const editSubmitting = ref(false)

const pwdVisible = ref(false)
const pwdFormRef = ref(null)
const pwdForm = reactive({ userId: null, password: '' })
const pwdRules = { password: [{ required: true, min: 6, message: '至少6位', trigger: 'blur' }] }
const pwdSubmitting = ref(false)

const profileLoading = ref(false)
const profileSubmitting = ref(false)
const profileForm = reactive({ avatar: '', intro: '', username: '', displayName: '' })
const profilePwdVisible = ref(false)
const profilePwdFormRef = ref(null)
const profilePwdInputRef = ref(null)
const profilePwdForm = reactive({
  oldUsername: '',
  oldPassword: '',
  newUsername: '',
  newPassword: '',
  confirmPassword: ''
})
const validateProfileConfirmPassword = (_rule, value, callback) => {
  if (value !== profilePwdForm.newPassword) {
    callback(new Error('两次输入的新密码不一致'))
  } else {
    callback()
  }
}
const profilePwdRules = {
  oldUsername: [{ required: true, message: '请输入当前账号', trigger: 'blur' }],
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '至少 6 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateProfileConfirmPassword, trigger: 'blur' }
  ]
}
const profilePwdSubmitting = ref(false)

watch(activeTab, (name) => {
  if (name === 'profile') loadProfile()
})

watch([filterKeyword, filterYear, filterCompanyType], () => {
  filterPage.value = 1
})
watch([filterPage, pageSize, filterKeyword, filterYear, filterCompanyType], () => {
  if (activeTab.value === 'list') loadStudents()
})

async function loadFilterOptions() {
  try {
    const data = await getAdminAll()
    filterOptionsSource.value = data || []
  } catch (_) {
    filterOptionsSource.value = []
  }
}

async function loadStudents() {
  loading.value = true
  try {
    const res = await getStudentPage({
      page: filterPage.value,
      size: pageSize.value,
      keyword: filterKeyword.value || undefined,
      gradYear: filterYear.value ?? undefined,
      companyType: filterCompanyType.value || undefined
    })
    students.value = res.content || []
    totalElements.value = res.totalElements ?? 0
  } finally {
    loading.value = false
  }
}

async function loadProfile() {
  profileLoading.value = true
  try {
    const me = await getMe()
    if (me) {
      profileForm.avatar = me.avatar ?? ''
      profileForm.intro = me.intro ?? ''
      profileForm.username = me.username ?? ''
      profileForm.displayName = me.displayName ?? ''
    }
  } finally {
    profileLoading.value = false
  }
}

async function beforeProfileAvatarUpload(file) {
  const base64 = await compressImageToWebP(file)
  if (base64) profileForm.avatar = base64
  return false
}

async function submitProfile() {
  profileSubmitting.value = true
  try {
    await updateMe({
      avatar: profileForm.avatar ?? '',
      displayName: (profileForm.displayName ?? '').trim(),
      intro: profileForm.intro ?? ''
    })
    ElMessage.success('保存成功')
  } finally {
    profileSubmitting.value = false
  }
}

function openProfilePwdModal() {
  profilePwdForm.oldUsername = profileForm.username || ''
  profilePwdForm.oldPassword = ''
  profilePwdForm.newUsername = ''
  profilePwdForm.newPassword = ''
  profilePwdForm.confirmPassword = ''
  profilePwdVisible.value = true
}

function onProfilePwdOpen() {
  nextTick(() => {
    profilePwdInputRef.value?.focus()
  })
}

function onProfilePwdClose() {
  profilePwdForm.oldUsername = ''
  profilePwdForm.oldPassword = ''
  profilePwdForm.newUsername = ''
  profilePwdForm.newPassword = ''
  profilePwdForm.confirmPassword = ''
}

function handleProfilePwdBeforeClose(done) {
  const hasInput = profilePwdForm.oldPassword || profilePwdForm.newPassword || profilePwdForm.confirmPassword || (profilePwdForm.newUsername && profilePwdForm.newUsername.trim())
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

async function submitProfilePwd() {
  try {
    await profilePwdFormRef.value?.validate()
  } catch {
    return
  }
  if (profilePwdForm.newPassword !== profilePwdForm.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  profilePwdSubmitting.value = true
  try {
    await updateMyPassword({
      oldUsername: profilePwdForm.oldUsername.trim(),
      oldPassword: profilePwdForm.oldPassword,
      newUsername: profilePwdForm.newUsername.trim(),
      newPassword: profilePwdForm.newPassword.trim()
    })
    ElMessage.success(profilePwdForm.newUsername.trim() ? '账号与密码已修改' : '密码已修改')
    profilePwdVisible.value = false
    await loadProfile()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || e.message || '修改失败')
  } finally {
    profilePwdSubmitting.value = false
  }
}

function openEdit(row) {
  const d = row.profile
  editForm.id = d?.id ?? null
  editForm.userId = row.userId
  editForm.realName = d?.realName || ''
  editForm.gender = d?.gender || ''
  editForm.gradYear = d?.gradYear ?? null
  editForm.degree = d?.degree || ''
  editForm.company = d?.company || ''
  editForm.companyType = d?.companyType || ''
  editForm.contact = d?.contact || ''
  editForm.position = d?.position || ''
  editForm.motto = d?.motto || ''
  editForm.message = d?.message || ''
  editForm.isVisible = d?.isVisible !== false
  editVisible.value = true
}

async function saveEdit() {
  const payload = {
    realName: editForm.realName,
    gender: editForm.gender,
    gradYear: editForm.gradYear,
    degree: editForm.degree,
    company: editForm.company,
    companyType: editForm.companyType,
    contact: editForm.contact,
    position: editForm.position,
    motto: editForm.motto,
    message: editForm.message,
    isVisible: editForm.isVisible
  }
  editSubmitting.value = true
  try {
    if (editForm.id) {
      await updateProfile(editForm.id, payload)
    } else if (editForm.userId) {
      await createProfile(editForm.userId, payload)
    }
    ElMessage.success('已保存')
    editVisible.value = false
    loadStudents()
  } finally {
    editSubmitting.value = false
  }
}

function openResetPwd(row) {
  pwdForm.userId = row.userId
  pwdForm.password = ''
  pwdVisible.value = true
}

async function savePwd() {
  await pwdFormRef.value?.validate().catch(() => {})
  pwdSubmitting.value = true
  try {
    await resetPassword(pwdForm.userId, pwdForm.password)
    ElMessage.success('密码已重置')
    pwdVisible.value = false
  } finally {
    pwdSubmitting.value = false
  }
}

async function toggleVisible(row) {
  if (!row.profile?.id) return
  try {
    await apiToggleVisible(row.profile.id)
    ElMessage.success('已更新')
    loadStudents()
  } catch (e) {}
}

async function doDelete(row) {
  try {
    await ElMessageBox.confirm('确定删除该学生账号及档案？', '提示', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteStudent(row.userId)
    ElMessage.success('已删除')
    loadStudents()
  } catch (e) {}
}

async function submitAdd() {
  await addFormRef.value?.validate().catch(() => {})
  addSubmitting.value = true
  try {
    await createStudent(addForm)
    ElMessage.success('添加成功')
    addForm.username = ''
    addForm.password = ''
    addForm.realName = ''
    loadStudents()
    activeTab.value = 'list'
  } finally {
    addSubmitting.value = false
  }
}

function logout() {
  clearAuth()
  router.push('/')
}

onMounted(() => {
  loadFilterOptions()
  loadStudents()
  if (route.query.tab === 'profile') {
    activeTab.value = 'profile'
  }
})
</script>

<style scoped>
.admin-page { min-height: 100vh; background: var(--m3-background); }
.header {
  display: flex; align-items: center; justify-content: space-between;
  background: var(--m3-surface); padding: 0 24px;
  box-shadow: var(--m3-elevation);
}
.header .header-actions { display: flex; align-items: center; gap: 8px; }
.el-main { padding: 24px; }
.tabs-with-profile {
  display: flex;
  align-items: center;
  gap: 16px;
}
.tabs-with-profile > :deep(.el-tabs) { flex: 1; min-width: 0; }
.profile-tab-pane { padding: 16px 0; }
.profile-card-inline { max-width: 560px; }
.profile-tab-pane .avatar-row { display: flex; align-items: center; gap: 16px; margin-bottom: 20px; }
.profile-tab-pane .my-avatar { width: 80px; height: 80px; border-radius: 50%; object-fit: cover; }
.profile-tab-pane .my-avatar.placeholder { display: flex; align-items: center; justify-content: center; font-size: 28px; color: #5c5c5c; }
.pwd-checklist { margin: -4px 0 8px 100px; font-size: 13px; color: #666; }
.check-item { display: flex; align-items: center; gap: 6px; }
.check-item .icon { font-weight: bold; }
.check-item.pass { color: var(--el-color-success); }
.list-wrap {
  max-width: 1100px;
  margin: 0 auto;
}
.list-toolbar { margin-bottom: 16px; }
.list-filters { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; }
.list-pagination { margin-top: 16px; display: flex; justify-content: flex-end; }
.add-student-wrap { display: flex; flex-wrap: wrap; gap: 24px; align-items: stretch; }
.add-card { flex: 0 1 400px; min-width: 280px; max-width: 400px; border-radius: 8px; display: flex; flex-direction: column; }
.batch-card { flex: 1 1 420px; min-width: 320px; border-radius: 8px; display: flex; flex-direction: column; }
.add-card :deep(.el-card__body),
.batch-card :deep(.el-card__body) { flex: 1; display: flex; flex-direction: column; }
.batch-card :deep(.el-card__body) { min-height: 0; }
.batch-form { flex: 1; display: flex; flex-direction: column; min-height: 0; }
.batch-form .el-form-item:nth-child(2) { flex: 1; min-height: 0; display: flex; flex-direction: column; }
.batch-form .el-form-item:nth-child(2) :deep(.el-form-item__content) { flex: 1; min-height: 0; }
.batch-form .el-form-item:nth-child(2) :deep(textarea) { height: 100% !important; min-height: 80px; }
.batch-form .el-form-item:last-of-type { margin-top: auto; }
.batch-card-title { font-size: 1rem; font-weight: 600; color: #1e293b; }
.batch-hint-one { margin: 0 0 16px; font-size: 12px; color: #64748b; line-height: 1.5; }
.batch-form { margin-top: 0; }
.batch-textarea :deep(textarea) { font-size: 13px; line-height: 1.5; }
.batch-actions { margin-bottom: 0; }
.admin-student-table { border-radius: 4px; box-shadow: 0 1px 3px rgba(0,0,0,0.06); }
.admin-student-table .el-table__cell { border-color: #ebeef5; }
.admin-student-table .column-company .cell {
  max-width: min(280px, 25vw);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
