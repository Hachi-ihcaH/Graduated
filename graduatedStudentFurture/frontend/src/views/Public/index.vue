<template>
  <div class="public-page">
    <!-- 粘性顶栏 -->
    <header class="header header-sticky">
      <div class="header-left">
        <img :src="logoUrl" alt="西南交通大学" class="header-logo" />
      </div>
      <div class="branding">
        <div class="branding-name-and-avatar">
          <span class="header-tag">{{ mentor?.displayName || '刘恒' }}</span>
          <img v-if="mentor?.avatar" :src="'data:image/webp;base64,' + mentor.avatar" class="header-mentor-avatar" alt="" />
        </div>
        <div class="brand-text">
          <h1 class="brand-title">{{ mentor?.intro || '毕业学生去向展示墙' }}</h1>
              </div>
      </div>
      <div class="header-actions">
        <template v-if="isLoggedIn">
          <router-link :to="isAdmin ? '/admin' : '/student'" class="header-btn-wrap">
            <el-button type="primary" class="header-btn">工作台</el-button>
          </router-link>
          <button type="button" class="header-logout-btn" @click="handleLogout">退出</button>
        </template>
        <router-link v-else :to="{ path: '/login', query: { redirect: route.fullPath || '/' } }" class="header-login-icon" title="登录">
          <span class="login-icon-svg" aria-hidden="true">
            <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="8" r="4"/><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/></svg>
          </span>
        </router-link>
      </div>
    </header>

    <div class="page-layout">
      <!-- 左侧：历届年份快捷入口 -->
      <aside class="side side-left">
        <div class="side-card">
          <h3 class="side-title">历届毕业</h3>
          <p class="side-desc">按年份快速筛选</p>
          <div class="side-year-list">
            <button
              v-for="y in yearOptionsAsc"
              :key="y"
              type="button"
              class="side-year-btn"
              :class="{ active: filterYear === y }"
              @click="filterYear = y"
            >
              {{ y }} 届
            </button>
            <button
              type="button"
              class="side-year-btn"
              :class="{ active: !filterYear }"
              @click="filterYear = ''"
            >
              全部
            </button>
          </div>
        </div>
      </aside>

      <div class="page-inner">
      <!-- 统计概览（参考 index.html） -->
      <section class="stats-section">
        <div class="stat-card">
          <p class="stat-label">已毕业总人数</p>
          <p class="stat-value">{{ statsTotal }}</p>
        </div>
        <div class="stat-card">
          <p class="stat-label">入职私企人数</p>
          <p class="stat-value stat-study">{{ statsPrivate }}</p>
        </div>
        <div class="stat-card">
          <p class="stat-label">入职国央企人数</p>
          <p class="stat-value stat-famous">{{ statsStateOwned }}</p>
        </div>
      </section>

      <!-- 筛选器（参考 index.html） -->
      <section class="filter-section">
        <div class="filter-row">
          <span class="filter-label">筛选：</span>
          <div class="filter-controls">
            <label class="filter-item">
              <span class="filter-item-label">毕业年份</span>
              <select v-model="filterYear" class="filter-select">
                <option value="">全部</option>
                <option v-for="y in yearOptions" :key="y" :value="y">{{ y }}</option>
              </select>
            </label>
            <label class="filter-item">
              <span class="filter-item-label">去向类型</span>
              <select v-model="filterTag" class="filter-select">
                <option v-for="tag in capsuleTags" :key="tag.value" :value="tag.value">{{ tag.label }}</option>
              </select>
            </label>
            <label class="filter-item">
              <span class="filter-item-label">性别</span>
              <select v-model="filterGender" class="filter-select">
                <option value="">全部</option>
                <option value="男">男</option>
                <option value="女">女</option>
              </select>
            </label>
            <label class="filter-item filter-search">
              <span class="filter-item-label">搜索</span>
              <el-input v-model="searchText" placeholder="姓名、去向..." clearable class="filter-search-input" />
            </label>
            <button type="button" class="btn-reset" @click="resetFilters">重置</button>
          </div>
        </div>
      </section>

      <!-- 按毕业年份分组展示 -->
      <div v-loading="loading" class="content-wrap">
        <el-empty v-if="!loading && filteredList.length === 0" description="暂无符合条件的数据" />
        <template v-else>
          <section
            v-for="(group, gi) in groupedByYear"
            :key="group.year"
            :class="['year-group', 'year-group--' + (gi % 6)]"
          >
            <h2 class="year-group-title">{{ group.year }} 届</h2>
            <div class="year-group-cards">
              <TransitionGroup name="card-list" tag="div" class="card-grid">
                <div
                  v-for="(item, index) in group.items"
                  :key="item.id"
                  class="dest-card card-hover"
                  :style="{ '--stagger': index }"
                  @click="openDrawer(item.id)"
                >
                  <div class="dest-card-inner">
                    <div class="dest-card-head">
                      <div class="dest-head-left">
                        <h3 class="dest-name">{{ item.realName || '—' }}</h3>
                        <span class="dest-meta">{{ item.gradYear || '—' }}届{{ item.degree ? ' · ' + item.degree : '' }}</span>
                      </div>
                      <span class="destination-tag" :class="destinationTagClass(item.companyType)">{{ item.company || '—' }}</span>
                    </div>
                    <div v-if="item.motto" class="dest-motto-wrap">
                      <span class="dest-motto-label">寄语</span>
                      <span class="dest-motto">{{ firstLine(item.motto) }}</span>
                    </div>
                  </div>
                </div>
              </TransitionGroup>
            </div>
          </section>
        </template>
      </div>
      </div>

      <!-- 右侧：去向类型快捷入口 -->
      <aside class="side side-right">
        <div class="side-card">
          <h3 class="side-title">去向类型</h3>
          <p class="side-desc">点击筛选</p>
          <div class="side-tag-list">
            <button
              v-for="tag in capsuleTags.filter(t => t.value)"
              :key="tag.value"
              type="button"
              :class="['side-tag-btn', sideTagColorClass(tag.value), { active: filterTag === tag.value }]"
              @click="filterTag = filterTag === tag.value ? '' : tag.value"
            >
              {{ tag.label }}
            </button>
          </div>
          <div class="side-stats">
            <p class="side-stat-line">当前筛选 <strong>{{ statsTotal }}</strong> 人</p>
          </div>
        </div>
      </aside>
    </div>

    <!-- 侧边抽屉：图片 + 三块 = ① 姓名 ② 其他信息 ③ 寄语与致恒哥 -->
    <Transition name="drawer">
      <div v-show="drawerVisible" class="drawer-overlay" @click.self="drawerVisible = false">
        <div class="drawer">
          <button class="drawer-close" @click="drawerVisible = false">×</button>
          <template v-if="detail">
            <div class="drawer-top">
              <img v-if="detail.avatar" :src="'data:image/webp;base64,' + detail.avatar" class="drawer-photo" alt="" loading="lazy" />
              <div v-else class="drawer-photo placeholder" :style="{ background: morandiColor(detail.realName) }">
                {{ (detail.realName || '?')[0] }}
              </div>
            </div>
            <!-- 第一块：姓名 + 届·学历 -->
            <div class="drawer-block drawer-name-block">
              <span class="drawer-name">{{ detail.realName }}</span>
              <span class="drawer-meta">{{ detail.gradYear ? detail.gradYear + ' 届' : '—' }}</span>
            </div>
            <!-- 第二块：其他信息 -->
            <div class="drawer-block drawer-info-block">
              <div class="drawer-params">
                <div class="param-item"><span class="param-label">性别</span><span>{{ detail.gender || '—' }}</span></div>
                <div class="param-item"><span class="param-label">学历</span><span>{{ detail.degree || '—' }}</span></div>
                <div class="param-item"><span class="param-label">单位性质</span><span>{{ detail.companyType || '—' }}</span></div>
                <div class="param-item"><span class="param-label">毕业去向</span><span>{{ detail.company || '—' }}</span></div>
                <div class="param-item"><span class="param-label">职位</span><span>{{ detail.position || '—' }}</span></div>
                <div class="param-item"><span class="param-label">联系方式</span><span>{{ detail.contact || '—' }}</span></div>
              </div>
            </div>
            <!-- 第三块：寄语 + 致恒哥 -->
            <div class="drawer-block drawer-quotes-block">
              <div class="drawer-quote-block">
                <div class="quote-label">寄语</div>
                <blockquote class="quote-text">{{ detail.motto || '—' }}</blockquote>
              </div>
              <div class="drawer-quote-block">
                <div class="quote-label">致导师</div>
                <blockquote class="quote-text">{{ detail.message || '—' }}</blockquote>
              </div>
            </div>
          </template>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getPublicAll, getMentor, getPublicDetail } from '../../api/publicApi'
import { getToken, getRole, clearAuth } from '../../api/auth'
import { morandiColor } from '../../utils/avatarUpload'
import logoUrl from '../../picture/西南交通大学-logo.svg'

const route = useRoute()
const router = useRouter()
/** 退出登录后让 isLoggedIn 重新计算，否则 localStorage 变更不会触发视图更新 */
const authVersion = ref(0)

const loading = ref(false)
const list = ref([])
const mentor = ref(null)
const searchText = ref('')
const filterTag = ref('')
const filterYear = ref('')
const filterGender = ref('')
const drawerVisible = ref(false)
const detail = ref(null)

const capsuleTags = [
  { label: '全部', value: '' },
  { label: '升学深造', value: '升学深造' },
  { label: '高校', value: '高校' },
  { label: '事业单位', value: '事业单位' },
  { label: '国央企', value: '国央企' },
  { label: '私企', value: '私企' },
  { label: '创业', value: '创业' },
  { label: '其他', value: '其他' }
]

const isLoggedIn = computed(() => {
  authVersion.value
  return !!getToken()
})
const isAdmin = computed(() => {
  authVersion.value
  return getRole() === 'ROLE_ADMIN'
})

const yearOptions = computed(() => {
  const years = [...new Set(list.value.map(d => d.gradYear).filter(Boolean))].sort((a, b) => String(b).localeCompare(String(a)))
  return years
})
/** 左侧栏用：年份升序 2022→2023→… */
const yearOptionsAsc = computed(() => [...yearOptions.value].reverse())

const filteredList = computed(() => {
  let arr = list.value
  if (filterYear.value) {
    arr = arr.filter(d => String(d.gradYear) === String(filterYear.value))
  }
  if (filterTag.value) {
    arr = arr.filter(d => (d.companyType || '').indexOf(filterTag.value) !== -1)
  }
  if (filterGender.value) {
    arr = arr.filter(d => (d.gender || '') === filterGender.value)
  }
  const q = (searchText.value || '').trim().toLowerCase()
  if (q) {
    arr = arr.filter(d =>
      (d.realName && d.realName.toLowerCase().includes(q)) ||
      (d.company && d.company.toLowerCase().includes(q))
    )
  }
  return arr
})

const statsTotal = computed(() => filteredList.value.length)
const statsPrivate = computed(() => filteredList.value.filter(d => d.companyType === '私企').length)
const statsStateOwned = computed(() => filteredList.value.filter(d => d.companyType === '国央企').length)

/** 按毕业年份分组，年份从小到大 2022、2023、2024… */
const groupedByYear = computed(() => {
  const list = filteredList.value
  const map = new Map()
  for (const item of list) {
    const y = item.gradYear != null ? item.gradYear : '—'
    if (!map.has(y)) map.set(y, [])
    map.get(y).push(item)
  }
  const years = [...map.keys()].sort((a, b) => {
    if (a === '—' || b === '—') return a === '—' ? 1 : -1
    return Number(a) - Number(b)
  })
  return years.map(year => ({ year, items: map.get(year) }))
})

function resetFilters() {
  filterYear.value = ''
  filterTag.value = ''
  filterGender.value = ''
  searchText.value = ''
}

/** 去向类型对应 index 样式：深造=紫、就业=绿、创业=粉 */
function destinationTagClass(companyType) {
  if (!companyType) return 'destination-就业'
  if (companyType === '升学深造') return 'destination-深造'
  if (companyType === '创业') return 'destination-自主创业'
  return 'destination-就业'
}

/** 右侧栏去向类型：每个标签单独颜色 */
function sideTagColorClass(value) {
  const map = {
    '升学深造': 'side-c-study',
    '高校': 'side-c-uni',
    '事业单位': 'side-c-cause',
    '国央企': 'side-c-state',
    '私企': 'side-c-private',
    '创业': 'side-c-startup',
    '其他': 'side-c-other'
  }
  return map[value] || 'side-c-other'
}

function firstLine(msg) {
  if (!msg) return ''
  const line = msg.split(/[\r\n]+/)[0] || ''
  return line.length > 24 ? line.slice(0, 24) + '…' : line
}

const TOP_COMPANIES = ['华为', '腾讯', '阿里巴巴', '阿里', '字节', '百度', '美团', '京东', '网易', '微软', '谷歌', '苹果', '清华大学', '清华', '北京大学', '北大', 'MIT', '斯坦福', '哈佛']
function isTopCompany(company) {
  if (!company) return false
  const c = company.toLowerCase()
  return TOP_COMPANIES.some(t => c.includes(t.toLowerCase()))
}

async function loadAll() {
  loading.value = true
  try {
    const res = await getPublicAll()
    list.value = res || []
  } finally {
    loading.value = false
  }
}

async function loadMentor() {
  try {
    mentor.value = await getMentor()
  } catch (_) {}
}

async function openDrawer(id) {
  try {
    detail.value = await getPublicDetail(id)
    drawerVisible.value = true
  } catch (_) {}
}

function handleLogout() {
  clearAuth()
  authVersion.value++
  router.push('/')
}

onMounted(() => {
  loadMentor()
  loadAll()
})
</script>

<style scoped>
.public-page {
  min-height: 100vh;
  font-family: var(--font-zh);
  position: relative;
  background: transparent;
}

.public-page::before,
.public-page::after {
  display: none;
}

.page-layout {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 100%;
}
@media (min-width: 1280px) {
  .page-layout {
    max-width: 1920px;
    margin: 0 auto;
    padding-left: 200px;
    padding-right: 200px;
    box-sizing: border-box;
  }
}
@media (min-width: 1536px) {
  .page-layout {
    padding-left: 220px;
    padding-right: 220px;
  }
}

.side {
  display: none;
}
@media (min-width: 1280px) {
  .side {
    display: block;
    position: fixed;
    top: 96px;
    bottom: 0;
    width: 200px;
    padding: 1.25rem 1rem 2rem;
    z-index: 50;
    box-sizing: border-box;
    overflow-y: auto;
    background: transparent;
  }
  .side-left { left: 0; }
  .side-right { right: 0; }
}
@media (min-width: 1536px) {
  .side {
    width: 220px;
    padding: 1.5rem 1.25rem 2rem;
  }
}

.side-card {
  background: rgba(255,255,255,0.92);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-radius: 1rem;
  padding: 1.25rem;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
  border: 1px solid rgba(226,232,240,0.6);
  font-family: var(--font-zh, 'Noto Sans SC', sans-serif);
  min-height: 120px;
  max-height: calc(100vh - 96px);
  overflow-y: auto;
}

.side-title {
  font-size: 1rem;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 0.25rem;
}
.side-desc {
  font-size: 0.75rem;
  color: #64748b;
  margin: 0 0 1rem;
}

.side-year-list {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}
.side-year-btn {
  width: 100%;
  padding: 0.5rem 0.75rem;
  border-radius: 0.5rem;
  border: 1px solid #e2e8f0;
  background: #fff;
  color: #475569;
  font-size: 0.875rem;
  font-weight: 500;
  font-family: inherit;
  text-align: left;
  cursor: pointer;
  transition: background 0.2s, border-color 0.2s, color 0.2s;
}
.side-year-btn:hover {
  background: #f1f5f9;
  border-color: #cbd5e1;
}
.side-year-btn.active {
  background: #6366f1;
  border-color: #6366f1;
  color: #fff;
}

.side-tag-list {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  margin-bottom: 1rem;
}
.side-tag-btn {
  width: 100%;
  padding: 0.5rem 0.75rem;
  border-radius: 0.5rem;
  border: none;
  font-size: 0.8125rem;
  font-weight: 600;
  font-family: inherit;
  text-align: center;
  cursor: pointer;
  transition: opacity 0.2s, transform 0.05s;
  color: #fff;
}
.side-tag-btn:hover { opacity: 0.92; }
.side-tag-btn.active {
  box-shadow: 0 0 0 2px #1e293b;
  transform: scale(1.02);
}
/* 右侧栏去向类型：每类一色 */
.side-tag-btn.side-c-study { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; }
.side-tag-btn.side-c-uni { background: linear-gradient(135deg, #0ea5e9 0%, #06b6d4 100%); color: #fff; }
.side-tag-btn.side-c-cause { background: linear-gradient(135deg, #10b981 0%, #34d399 100%); color: #fff; }
.side-tag-btn.side-c-state { background: linear-gradient(135deg, #f59e0b 0%, #fbbf24 100%); color: #1e293b; }
.side-tag-btn.side-c-private { background: linear-gradient(135deg, #8b5cf6 0%, #a78bfa 100%); color: #fff; }
.side-tag-btn.side-c-startup { background: linear-gradient(135deg, #ec4899 0%, #f472b6 100%); color: #fff; }
.side-tag-btn.side-c-other { background: linear-gradient(135deg, #64748b 0%, #94a3b8 100%); color: #fff; }

.side-stats {
  padding-top: 0.75rem;
  border-top: 1px solid #e2e8f0;
}
.side-stat-line {
  font-size: 0.8125rem;
  color: #64748b;
  margin: 0;
}
.side-stat-line strong {
  color: #1e293b;
  font-family: var(--font-num, 'Outfit', sans-serif);
}

.page-inner {
  position: relative;
  width: 100%;
  max-width: 72rem;
  margin: 0 auto;
  padding: 1rem 1rem 3rem;
  box-sizing: border-box;
}
@media (min-width: 640px) {
  .page-inner { padding: 1.5rem 1.5rem 3rem; }
}
@media (min-width: 1280px) {
  .page-inner {
    max-width: none;
    padding-left: 2rem;
    padding-right: 2rem;
  }
}
@media (min-width: 1536px) {
  .page-inner {
    padding-left: 2.5rem;
    padding-right: 2.5rem;
  }
}

/* ========== 粘性顶栏（配色 + 交互） ========== */
.header {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 24px;
  transition: all 0.4s ease;
  position: relative;
}
.header-sticky {
  position: sticky;
  top: 0;
  z-index: 100;
  height: 96px;
  min-height: 72px;
  max-height: 104px;
  overflow: hidden;
  background: rgba(255,255,255,0.98);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: none;
  box-shadow:
    0 1px 0 rgba(255,255,255,0.9) inset,
    0 4px 6px -2px rgba(0,0,0,0.05),
    0 10px 20px -5px rgba(0,0,0,0.08),
    0 20px 40px -10px rgba(0,0,0,0.06);
}
.header-sticky::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 12px;
  background: linear-gradient(180deg, #b91c1c 0%, #dc2626 50%, #ef4444 100%);
  opacity: 0.95;
}
.header-sticky::after {
  content: '';
  position: absolute;
  right: 0;
  top: 0;
  bottom: 0;
  width: 8px;
  background: linear-gradient(180deg, #b91c1c 0%, #dc2626 50%, #ef4444 100%);
  opacity: 0.95;
}
.header-left {
  position: absolute;
  left: 1rem;
  top: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  z-index: 1;
}
@media (min-width: 640px) {
  .header-left { left: 1.5rem; }
}
@media (min-width: 1280px) {
  .header-left { left: calc(200px + 2rem); }
}
@media (min-width: 1536px) {
  .header-left { left: calc(220px + 2.5rem); }
}
@media (min-width: 1920px) {
  .header-left { left: calc((100vw - 1920px) / 2 + 220px + 2.5rem); }
}
.header-logo {
  height: 100%;
  max-height: 96px;
  width: auto;
  object-fit: contain;
  object-position: left center;
  display: block;
}
.branding {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  align-items: center;
  gap: 16px;
  min-width: 0;
  max-width: calc(100% - 200px);
  cursor: default;
}
.branding-name-and-avatar {
  display: flex;
  align-items: center;
  gap: 8px;
  padding-right: 16px;
  position: relative;
}
.branding-name-and-avatar::after {
  content: '';
  position: absolute;
  right: 0;
  top: 12px;
  bottom: 12px;
  width: 1px;
  background: rgba(220,38,38,0.6);
}
.header-tag {
  font-family: var(--font-zh);
  font-size: 1.875rem;
  font-weight: 700;
  color: #dc2626;
  white-space: nowrap;
}
.header-mentor-avatar {
  width: 96px;
  height: 96px;
  max-height: 96px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}
/* 标题动态：渐变流动 + 入场 */
@keyframes brand-gradient-flow {
  0%, 100% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
}
@keyframes brand-fade-in {
  from { opacity: 0; transform: translateY(6px); }
  to { opacity: 1; transform: translateY(0); }
}
.brand-text {
  text-align: center;
  min-width: 0;
  animation: brand-fade-in 0.8s ease-out forwards;
}
.brand-title {
  font-family: var(--font-zh);
  font-size: 1.875rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  margin: 0;
  line-height: 1.2;
  position: relative;
  display: inline-block;
  background: linear-gradient(90deg, #b91c1c, #dc2626, #ef4444, #dc2626);
  background-size: 200% auto;
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  animation: brand-gradient-flow 4s ease-in-out infinite;
}
.brand-title::after {
  content: '';
  position: absolute;
  left: 50%;
  bottom: -4px;
  transform: translateX(-50%) scaleX(0);
  width: 60%;
  height: 3px;
  border-radius: 2px;
  background: linear-gradient(90deg, #dc2626, #ef4444);
  transition: transform 0.3s ease;
}
.branding:hover .brand-title::after { transform: translateX(-50%) scaleX(1); }
.brand-subtitle {
  font-family: var(--font-zh);
  font-size: 1rem;
  font-weight: 500;
  color: #b91c1c;
  margin: 2px 0 0;
  letter-spacing: 0.06em;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  transition: color 0.25s ease;
  opacity: 0;
  animation: brand-fade-in 0.8s ease-out 0.15s forwards;
}
.branding:hover .brand-subtitle { color: #991b1b; }
.header-actions {
  position: absolute;
  right: 24px;
  display: flex;
  align-items: center;
  gap: 12px;
}
.header-logout-btn {
  font-size: 0.9375rem;
  font-weight: 500;
  color: #64748b;
  background: none;
  border: none;
  cursor: pointer;
  padding: 0.35rem 0.5rem;
  border-radius: 6px;
  white-space: nowrap;
  transition: color 0.2s ease, background 0.2s ease;
}
.header-logout-btn:hover {
  color: #475569;
  background: rgba(0,0,0,0.06);
}
.header-btn-wrap {
  text-decoration: none;
}
.header-actions :deep(.header-btn) {
  border-radius: 9999px;
  padding: 0.5rem 1.25rem;
  font-weight: 600;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.header-actions :deep(.header-btn:hover),
.header-actions :deep(.header-btn:focus) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(99,102,241,0.35);
}

.header-login-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: linear-gradient(135deg, #b91c1c 0%, #dc2626 100%);
  color: #fff;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.header-login-icon:hover {
  transform: scale(1.08);
  box-shadow: 0 3px 10px rgba(220,38,38,0.45);
}
.login-icon-svg { display: flex; align-items: center; justify-content: center; }
.login-icon-svg svg { display: block; }

/* ========== 统计概览（参考 index.html） ========== */
.stats-section {
  display: grid;
  grid-template-columns: repeat(1, 1fr);
  gap: 1rem;
  margin-bottom: 2rem;
}
@media (min-width: 640px) { .stats-section { grid-template-columns: repeat(3, 1fr); } }
.stat-card {
  background: rgba(255,255,255,0.8);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-radius: 1rem;
  box-shadow: 0 10px 15px -3px rgba(0,0,0,0.1), 0 4px 6px -4px rgba(0,0,0,0.1);
  border: 1px solid rgba(226,232,240,0.6);
  padding: 1.25rem;
  text-align: center;
  cursor: default;
  transition: transform 0.25s ease, box-shadow 0.25s ease, border-color 0.25s ease, background 0.25s ease;
}
.stat-card:hover {
  transform: translateY(-4px) scale(1.02);
  box-shadow: 0 16px 24px -4px rgba(0,0,0,0.12), 0 8px 12px -6px rgba(0,0,0,0.08), 0 0 0 1px rgba(220,38,38,0.08);
  border-color: rgba(220,38,38,0.25);
  background: rgba(255,255,255,0.95);
}
.stat-card:hover .stat-value { transform: scale(1.03); }
.stat-card .stat-value { transition: transform 0.25s ease; display: inline-block; }
/* 统计+筛选区：中文统一 Noto Sans SC，数字统一 Outfit */
.stats-section,
.filter-section {
  --font-zh: 'Noto Sans SC', 'PingFang SC', 'Microsoft YaHei', sans-serif;
  --font-num: 'Outfit', 'Segoe UI', system-ui, sans-serif;
}

.stat-label {
  font-family: var(--font-zh);
  font-size: 0.875rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.06em;
  color: #475569;
  margin: 0;
}
.stat-value {
  font-family: var(--font-num);
  font-size: 2.5rem;
  font-weight: 700;
  color: #0ea5e9;
  margin: 0.35rem 0 0;
  line-height: 1.2;
  font-variant-numeric: tabular-nums;
  letter-spacing: -0.02em;
}
.stat-value.stat-study { color: #4f46e5; }
.stat-value.stat-famous { color: #059669; }

/* ========== 筛选器（参考 index.html） ========== */
.filter-section {
  font-family: var(--font-zh);
  background: rgba(255,255,255,0.8);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-radius: 1rem;
  box-shadow: 0 10px 15px -3px rgba(0,0,0,0.1), 0 4px 6px -4px rgba(0,0,0,0.1);
  border: 1px solid rgba(226,232,240,0.6);
  padding: 1.25rem;
  margin-bottom: 2rem;
}
.filter-row { display: flex; flex-wrap: wrap; align-items: center; gap: 1rem; }
.filter-label { font-weight: 600; color: #475569; font-size: 0.9375rem; }
.filter-controls { display: flex; flex-wrap: wrap; align-items: center; gap: 0.75rem; flex: 1; }
.filter-item { display: flex; align-items: center; gap: 0.5rem; }
.filter-item-label { font-size: 0.875rem; font-weight: 500; color: #64748b; white-space: nowrap; }
.filter-select {
  font-family: var(--font-zh);
  border-radius: 0.5rem;
  border: 1px solid #cbd5e1;
  background: #fff;
  padding: 0.5rem 0.75rem;
  color: #1e293b;
  min-width: 6rem;
  font-size: 0.875rem;
  font-weight: 500;
}
.filter-search-input { width: 140px; }
.filter-search-input :deep(.el-input__wrapper) { box-shadow: none; border: 1px solid #cbd5e1; border-radius: 0.5rem; }
.filter-search-input :deep(.el-input__inner) { font-family: var(--font-zh); font-weight: 500; }
.btn-reset {
  font-family: var(--font-zh);
  font-weight: 500;
  border-radius: 0.5rem;
  background: #e2e8f0;
  color: #475569;
  padding: 0.5rem 1rem;
  border: none;
  cursor: pointer;
  font-size: 0.875rem;
  transition: background 0.2s;
}
.btn-reset:hover { background: #cbd5e1; }

/* ========== 按年份分组 + 卡片列表（参考 index.html） ========== */
.content-wrap { min-height: 120px; }

.year-group {
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-radius: 1rem;
  padding: 1.25rem 1.5rem;
  margin-bottom: 1.5rem;
  border: 1px solid transparent;
  border-left-width: 4px;
  border-left-style: solid;
}
.year-group:last-child { margin-bottom: 0; }

/* 每年一色：靛蓝 / 翠绿 / 琥珀 / 玫红 / 天蓝 / 紫 */
.year-group--0 {
  background: linear-gradient(135deg, rgba(255,255,255,0.95) 0%, rgba(238,242,255,0.65) 100%);
  box-shadow: 0 10px 15px -3px rgba(79,70,229,0.12), 0 4px 6px -4px rgba(79,70,229,0.08);
  border-color: rgba(129,140,248,0.4);
  border-left-color: #6366f1;
}
.year-group--0 .year-group-title { color: #4338ca; }
.year-group--0 .year-group-title { border-bottom-color: rgba(99,102,241,0.28); }
.year-group--0 .year-group-title::before { background: linear-gradient(180deg, #6366f1 0%, #818cf8 100%); }

.year-group--1 {
  background: linear-gradient(135deg, rgba(255,255,255,0.95) 0%, rgba(236,253,245,0.65) 100%);
  box-shadow: 0 10px 15px -3px rgba(5,150,105,0.12), 0 4px 6px -4px rgba(5,150,105,0.08);
  border-color: rgba(52,211,153,0.4);
  border-left-color: #10b981;
}
.year-group--1 .year-group-title { color: #047857; }
.year-group--1 .year-group-title { border-bottom-color: rgba(16,185,129,0.28); }
.year-group--1 .year-group-title::before { background: linear-gradient(180deg, #10b981 0%, #34d399 100%); }

.year-group--2 {
  background: linear-gradient(135deg, rgba(255,255,255,0.95) 0%, rgba(255,251,235,0.75) 100%);
  box-shadow: 0 10px 15px -3px rgba(245,158,11,0.12), 0 4px 6px -4px rgba(245,158,11,0.08);
  border-color: rgba(251,191,36,0.45);
  border-left-color: #f59e0b;
}
.year-group--2 .year-group-title { color: #b45309; }
.year-group--2 .year-group-title { border-bottom-color: rgba(245,158,11,0.3); }
.year-group--2 .year-group-title::before { background: linear-gradient(180deg, #f59e0b 0%, #fbbf24 100%); }

.year-group--3 {
  background: linear-gradient(135deg, rgba(255,255,255,0.95) 0%, rgba(255,241,242,0.7) 100%);
  box-shadow: 0 10px 15px -3px rgba(244,63,94,0.12), 0 4px 6px -4px rgba(244,63,94,0.08);
  border-color: rgba(251,113,133,0.4);
  border-left-color: #f43f5e;
}
.year-group--3 .year-group-title { color: #be123c; }
.year-group--3 .year-group-title { border-bottom-color: rgba(244,63,94,0.28); }
.year-group--3 .year-group-title::before { background: linear-gradient(180deg, #f43f5e 0%, #fb7185 100%); }

.year-group--4 {
  background: linear-gradient(135deg, rgba(255,255,255,0.95) 0%, rgba(224,242,254,0.7) 100%);
  box-shadow: 0 10px 15px -3px rgba(14,165,233,0.12), 0 4px 6px -4px rgba(14,165,233,0.08);
  border-color: rgba(56,189,248,0.4);
  border-left-color: #0ea5e9;
}
.year-group--4 .year-group-title { color: #0369a1; }
.year-group--4 .year-group-title { border-bottom-color: rgba(14,165,233,0.28); }
.year-group--4 .year-group-title::before { background: linear-gradient(180deg, #0ea5e9 0%, #38bdf8 100%); }

.year-group--5 {
  background: linear-gradient(135deg, rgba(255,255,255,0.95) 0%, rgba(245,243,255,0.7) 100%);
  box-shadow: 0 10px 15px -3px rgba(139,92,246,0.12), 0 4px 6px -4px rgba(139,92,246,0.08);
  border-color: rgba(167,139,250,0.4);
  border-left-color: #8b5cf6;
}
.year-group--5 .year-group-title { color: #5b21b6; }
.year-group--5 .year-group-title { border-bottom-color: rgba(139,92,246,0.28); }
.year-group--5 .year-group-title::before { background: linear-gradient(180deg, #8b5cf6 0%, #a78bfa 100%); }

.year-group-title {
  font-size: 0.875rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  margin: 0 0 1rem;
  padding-bottom: 0.75rem;
  border-bottom: 2px solid transparent;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}
.year-group-title::before {
  content: '';
  width: 4px;
  height: 1rem;
  border-radius: 2px;
}
.year-group-cards { margin-top: 0; }

.card-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 1.5rem;
}
@media (min-width: 640px) { .card-grid { grid-template-columns: repeat(2, 1fr); } }
@media (min-width: 1024px) { .card-grid { grid-template-columns: repeat(3, 1fr); } }

.card-list-enter-active,
.card-list-leave-active,
.card-list-move { transition: all 0.4s ease; }
.card-list-enter-from { opacity: 0; transform: translateY(24px); }
.card-list-leave-to { opacity: 0; transform: translateY(-12px); }
.card-list-move { transition: transform 0.4s ease; }

.dest-card {
  background: #fff;
  border-radius: 1rem;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.1), 0 2px 4px -2px rgba(0,0,0,0.1);
  border: 1px solid rgba(226,232,240,0.6);
  overflow: hidden;
  cursor: pointer;
  animation: card-rise 0.5s ease backwards;
  animation-delay: calc(var(--stagger, 0) * 0.04s);
}
@keyframes card-rise {
  from { opacity: 0; transform: translateY(20px); }
}
.card-hover {
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.card-hover:hover {
  transform: translateY(-4px);
  box-shadow: 0 20px 25px -5px rgba(0,0,0,0.1), 0 8px 10px -6px rgba(0,0,0,0.1);
}

.dest-card-inner { padding: 1.25rem; }
.dest-card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.75rem;
}
.dest-head-left { min-width: 0; display: flex; align-items: baseline; flex-wrap: wrap; gap: 0 0.35rem; }
.dest-head-left .dest-name { font-size: 1.125rem; font-weight: 700; color: #1e293b; margin: 0; }
.dest-head-left .dest-meta { font-size: 0.75rem; color: #94a3b8; white-space: nowrap; }
.dest-card-head .destination-tag {
  flex-shrink: 0;
  display: inline-flex;
  align-items: center;
  padding: 0.35rem 0.75rem;
  border-radius: 9999px;
  font-weight: 600;
  font-size: 0.9rem;
}
.destination-深造 { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; }
.destination-就业 { background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%); color: white; }
.destination-自主创业 { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); color: white; }
.dest-motto-wrap {
  margin-top: 0.75rem;
  display: flex;
  align-items: baseline;
  gap: 0.5rem;
  min-width: 0;
}
.dest-motto-label {
  font-size: 0.75rem;
  color: #94a3b8;
  flex-shrink: 0;
}
.dest-motto {
  margin: 0;
  font-size: 0.875rem;
  color: #475569;
  font-style: italic;
  border-left: 2px solid #cbd5e1;
  padding-left: 0.5rem;
  line-height: 1.5;
  min-width: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* ========== 抽屉：三分之一大图 + 人物专访 + 致恒哥手写体与引号 ========== */
.drawer-overlay {
  position: fixed;
  inset: 0;
  z-index: 1000;
  background: rgba(0,0,0,0.25);
  backdrop-filter: blur(6px);
  -webkit-backdrop-filter: blur(6px);
  transition: opacity 0.4s ease;
}
.drawer {
  position: absolute;
  top: 0;
  right: 0;
  width: 48%;
  min-width: 380px;
  max-width: 560px;
  height: 100%;
  background: rgba(253,252,251,0.98);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  box-shadow: -8px 0 40px rgba(0,0,0,0.08);
  overflow-y: auto;
  overflow-x: hidden;
  display: flex;
  flex-direction: column;
  transition: transform 0.4s cubic-bezier(0.4,0,0.2,1);
}
.drawer-close {
  position: absolute;
  top: 16px;
  right: 16px;
  width: 40px;
  height: 40px;
  border: none;
  background: rgba(0,0,0,0.06);
  border-radius: 50%;
  font-size: 24px;
  cursor: pointer;
  z-index: 2;
  transition: all 0.4s ease;
}
.drawer-close:hover { background: rgba(0,0,0,0.12); }

.drawer-top {
  position: relative;
  flex-shrink: 0;
  height: 48vh;
  min-height: 280px;
  max-height: 420px;
  overflow: hidden;
  border-radius: 0 0 20px 20px;
  background: rgba(0,0,0,0.04);
  display: flex;
  align-items: center;
  justify-content: center;
}
/* 顶部装饰条 */
.drawer-top::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, rgba(26,115,232,0.6) 0%, rgba(26,115,232,0.9) 50%, rgba(26,115,232,0.6) 100%);
  z-index: 1;
}
/* 顶部渐变遮罩，增强层次 */
.drawer-top::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 100px;
  background: linear-gradient(to bottom, rgba(0,0,0,0.18) 0%, rgba(0,0,0,0.04) 50%, transparent 100%);
  pointer-events: none;
  z-index: 1;
}
.drawer-photo {
  max-width: 100%;
  max-height: 100%;
  width: auto;
  height: auto;
  object-fit: contain;
  object-position: center center;
  display: block;
}
.drawer-photo.placeholder {
  width: 100%;
  height: 100%;
  min-height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 64px;
  color: #5c5c5c;
}
/* 三块通用 */
.drawer-block {
  flex-shrink: 0;
  padding: 20px 28px;
  background: rgba(253,252,251,0.98);
  border-bottom: 1px solid rgba(0,0,0,0.06);
}
.drawer-block:last-of-type { border-bottom: none; }

/* 第一块：姓名 + 届·学历（并列展示） */
.drawer-name-block {
  padding-top: 22px;
  padding-bottom: 22px;
  display: flex;
  flex-direction: row;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 0.5rem 1rem;
}
.drawer-name {
  font-size: 22px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0;
}
.drawer-name-block .drawer-meta {
  font-size: 14px;
  color: #64748b;
  margin: 0;
}

/* 第二块：其他信息（性别 男 并列展示） */
.drawer-info-block .drawer-params {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 0.5rem 1.5rem;
  margin: 0;
}
@media (max-width: 420px) {
  .drawer-info-block .drawer-params { grid-template-columns: 1fr; }
}
.drawer-info-block .param-item {
  display: flex;
  flex-direction: row;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 0.25rem;
}
.drawer-info-block .param-label {
  font-size: 0.875rem;
  font-weight: 500;
  color: #64748b;
  flex-shrink: 0;
}
.drawer-info-block .param-label::after {
  content: '：';
  margin-right: 0.15rem;
}
.drawer-info-block .param-item > span:last-child {
  font-size: 0.875rem;
  font-weight: 500;
  color: #1e293b;
  word-break: break-word;
}

/* 第三块：寄语 + 致恒哥 */
.drawer-quotes-block {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding-bottom: 40px;
  overflow-y: auto;
}
.drawer-quotes-block .drawer-quote-block { margin: 0; }
.drawer-params { margin: 0; }
.param-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.param-label {
  font-size: 0.75rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.06em;
  color: #64748b;
}

/* 寄语 / 致恒哥：与首页卡片、参数标签统一 */
.drawer-quote-block {
  background: #fff;
  border-radius: 1rem;
  border: 1px solid rgba(226,232,240,0.6);
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
  padding: 1rem 1.25rem;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}
.drawer-quote-block:hover {
  border-color: rgba(148,163,184,0.5);
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.06), 0 2px 4px -2px rgba(0,0,0,0.04);
}
.quote-label {
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  color: #64748b;
  margin-bottom: 0.5rem;
  font-weight: 600;
}
.quote-text {
  margin: 0;
  font-size: 0.875rem;
  line-height: 1.6;
  color: #475569;
  border-left: 2px solid #cbd5e1;
  padding-left: 0.75rem;
  white-space: pre-wrap;
  transition: border-left-color 0.2s ease, color 0.2s ease;
}
.drawer-quote-block:hover .quote-text {
  border-left-color: #94a3b8;
  color: #334155;
}

.drawer-enter-active,
.drawer-leave-active { transition: opacity 0.4s ease; }
.drawer-enter-from,
.drawer-leave-to { opacity: 0; }
.drawer-enter-active .drawer,
.drawer-leave-active .drawer { transition: transform 0.4s cubic-bezier(0.4,0,0.2,1); }
.drawer-enter-from .drawer,
.drawer-leave-to .drawer { transform: translateX(100%); }
</style>
