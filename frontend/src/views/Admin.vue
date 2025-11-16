<template>
  <div class="admin-panel">
    <!-- 登录页面 -->
    <div v-if="!admin" class="admin-login">
      <div class="login-background"></div>
      <div class="login-container">
        <div class="login-card">
          <div class="login-header">
            <div class="login-icon">
              <el-icon size="48"><Lock /></el-icon>
            </div>
            <h2>管理员登录</h2>
            <p>宠物领养管理系统</p>
          </div>
          <el-form :model="loginForm" class="login-form">
            <el-form-item>
              <el-input 
                v-model="loginForm.username" 
                placeholder="请输入管理员用户名"
                size="large"
                prefix-icon="User"
              />
            </el-form-item>
            <el-form-item>
              <el-input 
                v-model="loginForm.password" 
                type="password" 
                placeholder="请输入密码"
                size="large"
                prefix-icon="Lock"
                @keyup.enter="handleLogin"
              />
            </el-form-item>
            <el-form-item>
              <el-button 
                type="primary" 
                @click="handleLogin" 
                :loading="loginLoading"
                size="large"
                class="login-button"
              >
                登录
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>

    <!-- 管理后台 -->
    <div v-else class="admin-dashboard">
      <el-container class="dashboard-container">
        <!-- 顶部导航栏 -->
        <el-header class="admin-header">
          <div class="header-left">
            <div class="logo-section">
              <el-icon class="logo-icon"><DataAnalysis /></el-icon>
              <h2>宠物领养管理系统</h2>
            </div>
          </div>
          <div class="header-right">
            <el-dropdown trigger="click">
              <div class="user-info">
                <el-avatar class="user-avatar" :size="32">
                  {{ (admin.realName || admin.username).charAt(0) }}
                </el-avatar>
                <span class="user-name">{{ admin.realName || admin.username }}</span>
                <el-icon><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="handleLogout">
                    <el-icon><SwitchButton /></el-icon>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>

        <el-container class="main-container">
          <!-- 侧边栏 -->
          <el-aside width="240px" class="admin-sidebar">
            <el-menu 
              :default-active="activeMenu" 
              @select="handleMenuSelect"
              class="admin-menu"
              :collapse="false"
            >
              <el-menu-item index="dashboard" class="menu-item">
                <el-icon><Odometer /></el-icon>
                <span>数据统计</span>
              </el-menu-item>
              <el-menu-item index="applications" class="menu-item">
                <el-icon><Document /></el-icon>
                <span>领养申请</span>
              </el-menu-item>
              <el-menu-item index="pets" class="menu-item">
                <el-icon><Postcard /></el-icon>
                <span>宠物管理</span>
              </el-menu-item>
              <el-menu-item index="users" class="menu-item">
                <el-icon><User /></el-icon>
                <span>用户管理</span>
              </el-menu-item>
            </el-menu>
          </el-aside>

          <!-- 主内容区 -->
          <el-main class="admin-main">
            <!-- 数据统计 -->
            <div v-if="activeMenu === 'dashboard'" class="dashboard">
              <div class="page-header">
                <h1>数据统计</h1>
                <p>系统运营数据总览</p>
              </div>
              
              <el-row :gutter="24" v-loading="dashboardLoading" class="stats-row">
                <el-col :span="6">
                  <el-card class="stat-card users-card" shadow="hover">
                    <div class="stat-content">
                      <div class="stat-left">
                        <div class="stat-number">{{ dashboardData.totalUsers || 0 }}</div>
                        <div class="stat-label">注册用户</div>
                      </div>
                      <div class="stat-icon">
                        <el-icon><User /></el-icon>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="stat-card pets-card" shadow="hover">
                    <div class="stat-content">
                      <div class="stat-left">
                        <div class="stat-number">{{ dashboardData.totalPets || 0 }}</div>
                        <div class="stat-label">宠物总数</div>
                      </div>
                      <div class="stat-icon">
                        <el-icon><Postcard /></el-icon>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="stat-card available-card" shadow="hover">
                    <div class="stat-content">
                      <div class="stat-left">
                        <div class="stat-number">{{ dashboardData.availablePets || 0 }}</div>
                        <div class="stat-label">待领养</div>
                      </div>
                      <div class="stat-icon">
                        <el-icon><CircleCheck /></el-icon>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="stat-card pending-card" shadow="hover">
                    <div class="stat-content">
                      <div class="stat-left">
                        <div class="stat-number">{{ dashboardData.pendingApplications || 0 }}</div>
                        <div class="stat-label">待审核申请</div>
                      </div>
                      <div class="stat-icon">
                        <el-icon><Clock /></el-icon>
                      </div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>

            <!-- 领养申请管理 -->
            <div v-if="activeMenu === 'applications'" class="applications">
              <div class="page-header">
                <h1>领养申请管理</h1>
                <p>审核和处理用户的宠物领养申请</p>
              </div>
              
              <el-card class="table-card" shadow="never">
                <template #header>
                  <div class="card-header">
                    <span>申请列表</span>
                    <div class="filter-section">
                      <el-select 
                        v-model="applicationFilters.status" 
                        placeholder="筛选状态" 
                        clearable 
                        @change="fetchApplications"
                        style="width: 140px"
                      >
                        <el-option label="待审核" :value="0" />
                        <el-option label="审核通过" :value="1" />
                        <el-option label="审核拒绝" :value="2" />
                      </el-select>
                    </div>
                  </div>
                </template>
                
                <el-table :data="applications" v-loading="applicationsLoading" class="modern-table">
                  <el-table-column prop="id" label="申请ID" width="80" />
                  <el-table-column prop="applicantName" label="申请人" width="120" />
                  <el-table-column prop="applicantPhone" label="联系电话" width="130" />
                  <el-table-column prop="applicationTime" label="申请时间" width="160">
                    <template #default="scope">
                      {{ formatDate(scope.row.applicationTime) }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="status" label="状态" width="100">
                    <template #default="scope">
                      <el-tag v-if="scope.row.status === 0" type="warning">待审核</el-tag>
                      <el-tag v-else-if="scope.row.status === 1" type="success">审核通过</el-tag>
                      <el-tag v-else-if="scope.row.status === 2" type="danger">审核拒绝</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="200">
                    <template #default="scope">
                      <el-button-group v-if="scope.row.status === 0">
                        <el-button size="small" type="success" @click="reviewApplication(scope.row.id, 1)">
                          通过
                        </el-button>
                        <el-button size="small" type="danger" @click="reviewApplication(scope.row.id, 2)">
                          拒绝
                        </el-button>
                      </el-button-group>
                      <el-button size="small" type="primary" link @click="viewApplication(scope.row)">
                        查看详情
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-card>
            </div>

            <!-- 宠物管理 -->
            <div v-if="activeMenu === 'pets'" class="pets">
              <div class="page-header">
                <h1>宠物管理</h1>
                <p>管理系统中的宠物信息</p>
              </div>
              
              <el-card class="table-card" shadow="never">
                <template #header>
                  <div class="card-header">
                    <span>宠物列表</span>
                  </div>
                </template>
                
                <el-table :data="pets" v-loading="petsLoading" class="modern-table">
                  <el-table-column prop="id" label="ID" width="60" />
                  <el-table-column prop="name" label="名字" width="100" />
                  <el-table-column prop="type" label="类型" width="80" />
                  <el-table-column prop="breed" label="品种" width="120" />
                  <el-table-column prop="age" label="年龄(月)" width="80" />
                  <el-table-column prop="location" label="地区" width="120" />
                  <el-table-column prop="status" label="状态" width="100">
                    <template #default="scope">
                      <el-tag v-if="scope.row.status === 1" type="success">待领养</el-tag>
                      <el-tag v-else-if="scope.row.status === 2" type="warning">已预约</el-tag>
                      <el-tag v-else-if="scope.row.status === 3" type="info">已领养</el-tag>
                      <el-tag v-else type="danger">已下架</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="200">
                    <template #default="scope">
                      <el-button-group>
                        <el-button size="small" @click="updatePetStatus(scope.row.id, scope.row.status === 0 ? 1 : 0)">
                          {{ scope.row.status === 0 ? '上架' : '下架' }}
                        </el-button>
                        <el-button size="small" type="danger" @click="deletePet(scope.row.id)">
                          删除
                        </el-button>
                      </el-button-group>
                    </template>
                  </el-table-column>
                </el-table>
              </el-card>
            </div>

            <!-- 用户管理 -->
            <div v-if="activeMenu === 'users'" class="users">
              <div class="page-header">
                <h1>用户管理</h1>
                <p>管理注册用户信息</p>
              </div>
              
              <el-card class="table-card" shadow="never">
                <template #header>
                  <div class="card-header">
                    <span>用户列表</span>
                  </div>
                </template>
                
                <el-table :data="users" v-loading="usersLoading" class="modern-table">
                  <el-table-column prop="id" label="ID" width="60" />
                  <el-table-column prop="username" label="用户名" width="120" />
                  <el-table-column prop="realName" label="真实姓名" width="120" />
                  <el-table-column prop="email" label="邮箱" width="180" />
                  <el-table-column prop="phone" label="手机号" width="130" />
                  <el-table-column prop="createTime" label="注册时间" width="160">
                    <template #default="scope">
                      {{ formatDate(scope.row.createTime) }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="status" label="状态" width="80">
                    <template #default="scope">
                      <el-tag v-if="scope.row.status === 1" type="success">正常</el-tag>
                      <el-tag v-else type="danger">禁用</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="120">
                    <template #default="scope">
                      <el-button 
                        size="small" 
                        :type="scope.row.status === 1 ? 'danger' : 'success'"
                        @click="updateUserStatus(scope.row.id, scope.row.status === 1 ? 0 : 1)"
                      >
                        {{ scope.row.status === 1 ? '禁用' : '启用' }}
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-card>
            </div>
          </el-main>
        </el-container>
      </el-container>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Odometer, 
  Document, 
  User, 
  Postcard, 
  Lock, 
  DataAnalysis, 
  ArrowDown, 
  SwitchButton,
  CircleCheck,
  Clock
} from '@element-plus/icons-vue'

export default {
  name: 'Admin',
  components: {
    Odometer,
    Document,
    User,
    Postcard,
    Lock,
    DataAnalysis,
    ArrowDown,
    SwitchButton,
    CircleCheck,
    Clock
  },
  setup() {
    const admin = ref(null)
    const activeMenu = ref('dashboard')
    const loginLoading = ref(false)
    const dashboardLoading = ref(false)
    const applicationsLoading = ref(false)
    const petsLoading = ref(false)
    const usersLoading = ref(false)
    
    const loginForm = reactive({
      username: '',
      password: ''
    })
    
    const dashboardData = ref({})
    const applications = ref([])
    const pets = ref([])
    const users = ref([])
    
    const applicationFilters = reactive({
      status: null
    })

    const handleLogin = async () => {
      // 验证输入
      if (!loginForm.username || !loginForm.username.trim()) {
        ElMessage.warning('请输入用户名')
        return
      }
      if (!loginForm.password || !loginForm.password.trim()) {
        ElMessage.warning('请输入密码')
        return
      }
      
      loginLoading.value = true
      try {
        const response = await axios.post('/admin/login', loginForm)
        if (response.data.code === 200) {
          admin.value = response.data.data
          localStorage.setItem('admin', JSON.stringify(admin.value))
          ElMessage.success('登录成功')
          fetchDashboard()
        } else {
          ElMessage.error(response.data.message || '登录失败')
        }
      } catch (error) {
        // 显示详细的错误信息
        if (error.response && error.response.data && error.response.data.message) {
          ElMessage.error(error.response.data.message)
        } else if (error.message) {
          ElMessage.error('登录失败: ' + error.message)
        } else {
          ElMessage.error('登录失败，请检查网络连接或联系管理员')
        }
        console.error('登录错误:', error)
      } finally {
        loginLoading.value = false
      }
    }

    const handleLogout = () => {
      admin.value = null
      localStorage.removeItem('admin')
      ElMessage.success('已退出登录')
    }

    const handleMenuSelect = (index) => {
      activeMenu.value = index
      
      switch (index) {
        case 'dashboard':
          fetchDashboard()
          break
        case 'applications':
          fetchApplications()
          break
        case 'pets': 
          fetchPets()
          break
        case 'users':
          fetchUsers()
          break
      }
    }

    const fetchDashboard = async () => {
      dashboardLoading.value = true
      try {
        const response = await axios.get('/admin/dashboard')
        if (response.data.code === 200) {
          dashboardData.value = response.data.data
        }
      } catch (error) {
        console.error('获取统计数据失败:', error)
      } finally {
        dashboardLoading.value = false
      }
    }

    const fetchApplications = async () => {
      applicationsLoading.value = true
      try {
        const params = { ...applicationFilters }
        const response = await axios.get('/adoption/list', { params })
        if (response.data.code === 200) {
          applications.value = response.data.data.records || []
        }
      } catch (error) {
        console.error('获取申请列表失败:', error)
      } finally {
        applicationsLoading.value = false
      }
    }

    const fetchPets = async () => {
      petsLoading.value = true
      try {
        const response = await axios.get('/admin/pets')
        if (response.data.code === 200) {
          pets.value = response.data.data.records || []
        }
      } catch (error) {
        console.error('获取宠物列表失败:', error)
      } finally {
        petsLoading.value = false
      }
    }

    const fetchUsers = async () => {
      usersLoading.value = true
      try {
        const response = await axios.get('/admin/users')
        if (response.data.code === 200) {
          users.value = response.data.data.records || []
        }
      } catch (error) {
        console.error('获取用户列表失败:', error)
      } finally {
        usersLoading.value = false
      }
    }

    const reviewApplication = async (id, status) => {
      try {
        const remark = status === 2 ? await ElMessageBox.prompt('请输入拒绝原因', '审核拒绝') : null
        const params = {
          status,
          reviewerId: admin.value.id,
          remark: remark ? remark.value : undefined
        }
        
        const response = await axios.put(`/adoption/review/${id}`, null, { params })
        if (response.data.code === 200) {
          ElMessage.success('审核成功')
          fetchApplications()
          fetchDashboard()
        } else {
          ElMessage.error(response.data.message)
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('审核失败')
        }
      }
    }

    const updatePetStatus = async (id, status) => {
      try {
        const response = await axios.put(`/admin/pets/${id}/status`, null, { params: { status } })
        if (response.data.code === 200) {
          ElMessage.success(response.data.message)
          fetchPets()
        } else {
          ElMessage.error(response.data.message)
        }
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }

    const deletePet = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除这个宠物信息吗？', '确认删除')
        const response = await axios.delete(`/admin/pets/${id}`)
        if (response.data.code === 200) {
          ElMessage.success('删除成功')
          fetchPets()
        } else {
          ElMessage.error(response.data.message)
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败')
        }
      }
    }

    const updateUserStatus = async (id, status) => {
      try {
        const response = await axios.put(`/admin/users/${id}/status`, null, { params: { status } })
        if (response.data.code === 200) {
          ElMessage.success(response.data.message)
          fetchUsers()
        } else {
          ElMessage.error(response.data.message)
        }
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }

    const formatDate = (dateString) => {
      if (!dateString) return ''
      return new Date(dateString).toLocaleString('zh-CN')
    }

    const viewApplication = (application) => {
      ElMessageBox.alert(`
        申请人：${application.applicantName}
        联系电话：${application.applicantPhone}
        微信：${application.applicantWechat || '未填写'}
        地址：${application.applicantAddress}
        养宠经验：${application.experience || '无'}
        领养原因：${application.reason}
        居住条件：${application.livingCondition || '未填写'}
        家庭成员：${application.familyMembers || '未填写'}
      `, '申请详情', {
        dangerouslyUseHTMLString: false
      })
    }

    onMounted(() => {
      const savedAdmin = localStorage.getItem('admin')
      if (savedAdmin) {
        admin.value = JSON.parse(savedAdmin)
        fetchDashboard()
      }
    })

    return {
      admin,
      activeMenu,
      loginLoading,
      dashboardLoading,
      applicationsLoading,
      petsLoading,
      usersLoading,
      loginForm,
      dashboardData,
      applications,
      pets,
      users,
      applicationFilters,
      handleLogin,
      handleLogout,
      handleMenuSelect,
      reviewApplication,
      updatePetStatus,
      deletePet,
      updateUserStatus,
      formatDate,
      viewApplication
    }
  }
}
</script>

<style scoped>
.admin-panel {
  min-height: 100vh;
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

/* 登录页面样式 */
.admin-login {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  overflow: hidden;
}

.login-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  background-size: 400% 400%;
  animation: gradientShift 15s ease infinite;
}

@keyframes gradientShift {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

.login-container {
  position: relative;
  z-index: 1;
}

.login-card {
  width: 420px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 24px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.login-icon {
  margin-bottom: 20px;
  color: #667eea;
}

.login-header h2 {
  margin: 0 0 10px 0;
  color: #1a1a1a;
  font-size: 28px;
  font-weight: 700;
}

.login-header p {
  margin: 0;
  color: #666;
  font-size: 16px;
}

.login-form .el-form-item {
  margin-bottom: 24px;
}

.login-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
  transition: all 0.3s ease;
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
}

/* 管理后台样式 */
.admin-dashboard {
  height: 100vh;
  background: #f8fafc;
}

.dashboard-container {
  height: 100vh;
}

.admin-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 32px;
  height: 64px;
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.1);
  z-index: 1000;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon {
  font-size: 32px;
  color: white;
}

.admin-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 16px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.user-info:hover {
  background: rgba(255, 255, 255, 0.1);
}

.user-avatar {
  background: rgba(255, 255, 255, 0.2);
  color: white;
  font-weight: 600;
}

.user-name {
  font-size: 14px;
  font-weight: 500;
}

.main-container {
  height: calc(100vh - 64px);
}

/* 侧边栏样式 */
.admin-sidebar {
  background: white;
  border-right: 1px solid #e5e7eb;
  box-shadow: 2px 0 10px rgba(0, 0, 0, 0.05);
}

.admin-menu {
  border-right: none;
  padding: 20px 0;
}

.menu-item {
  margin: 8px 16px;
  border-radius: 12px;
  height: 48px;
  transition: all 0.3s ease;
}

.menu-item:hover {
  background: #f3f4f6 !important;
  color: #667eea !important;
}

.menu-item.is-active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
  color: white !important;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.menu-item .el-icon {
  margin-right: 12px;
  font-size: 18px;
}

/* 主内容区样式 */
.admin-main {
  padding: 32px;
  background: #f8fafc;
  overflow-y: auto;
}

.page-header {
  margin-bottom: 32px;
}

.page-header h1 {
  margin: 0 0 8px 0;
  color: #1a1a1a;
  font-size: 32px;
  font-weight: 700;
}

.page-header p {
  margin: 0;
  color: #6b7280;
  font-size: 16px;
}

/* 统计卡片样式 */
.stats-row {
  margin-bottom: 32px;
}

.stat-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  overflow: hidden;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.1);
}

.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px;
}

.stat-left {
  flex: 1;
}

.stat-number {
  font-size: 36px;
  font-weight: 700;
  margin-bottom: 8px;
  line-height: 1;
}

.stat-label {
  color: #6b7280;
  font-size: 14px;
  font-weight: 500;
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
}

.users-card .stat-number { color: #3b82f6; }
.users-card .stat-icon { background: #dbeafe; color: #3b82f6; }

.pets-card .stat-number { color: #f59e0b; }
.pets-card .stat-icon { background: #fef3c7; color: #f59e0b; }

.available-card .stat-number { color: #10b981; }
.available-card .stat-icon { background: #d1fae5; color: #10b981; }

.pending-card .stat-number { color: #ef4444; }
.pending-card .stat-icon { background: #fee2e2; color: #ef4444; }

/* 表格卡片样式 */
.table-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
}

.filter-section {
  display: flex;
  gap: 16px;
}

.modern-table {
  border: none;
}

.modern-table .el-table__header-wrapper {
  background: #f8fafc;
}

.modern-table .el-table__header th {
  background: #f8fafc;
  color: #374151;
  font-weight: 600;
  border: none;
  padding: 16px 12px;
}

.modern-table .el-table__body tr {
  transition: all 0.3s ease;
}

.modern-table .el-table__body tr:hover {
  background: #f8fafc;
}

.modern-table .el-table__body td {
  border: none;
  padding: 16px 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .admin-sidebar {
    width: 200px !important;
  }
  
  .admin-main {
    padding: 16px;
  }
  
  .stats-row .el-col {
    margin-bottom: 16px;
  }
  
  .page-header h1 {
    font-size: 24px;
  }
}
</style>
