<template>
  <div id="app">
    <el-container class="layout-container">
      <el-header class="header">
        <div class="header-content">
          <div class="logo">
            <h2>宠物领养系统</h2>
          </div>
          <div class="nav-menu">
            <router-link to="/" class="nav-item">首页</router-link>
            <router-link to="/pets" class="nav-item">宠物列表</router-link>
            <router-link to="/publish" class="nav-item">发布宠物</router-link>
            <router-link to="/admin" class="nav-item">管理后台</router-link>
            <router-link to="/about" class="nav-item">关于我们</router-link>
          </div>
          <div class="user-actions">
            <template v-if="!user">
              <el-button type="primary" @click="showLogin = true">登录</el-button>
              <el-button @click="showRegister = true">注册</el-button>
            </template>
            <template v-else>
              <span>欢迎，{{ user.username }}</span>
              <el-button @click="logout" type="text">退出</el-button>
            </template>
          </div>
        </div>
      </el-header>
      
      <el-main class="main">
        <router-view />
      </el-main>
      
      <el-footer class="footer">
        <p>&copy; 2023 宠物领养系统 - 让每个小生命都有温暖的家</p>
      </el-footer>
    </el-container>

    <!-- 登录对话框 -->
    <el-dialog v-model="showLogin" title="用户登录" width="400px">
      <el-form :model="loginForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="loginForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showLogin = false">取消</el-button>
        <el-button type="primary" @click="handleLogin">登录</el-button>
      </template>
    </el-dialog>

    <!-- 注册对话框 -->
    <el-dialog v-model="showRegister" title="用户注册" width="400px">
      <el-form :model="registerForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="registerForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="registerForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="registerForm.phone" placeholder="请输入手机号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRegister = false">取消</el-button>
        <el-button type="primary" @click="handleRegister">注册</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

export default {
  name: 'App',
  setup() {
    const user = ref(null)
    const showLogin = ref(false)
    const showRegister = ref(false)
    
    const loginForm = reactive({
      username: '',
      password: ''
    })
    
    const registerForm = reactive({
      username: '',
      email: '',
      password: '',
      phone: ''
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
      
      try {
        const response = await axios.post('/users/login', loginForm)
        if (response.data.code === 200) {
          user.value = response.data.data
          localStorage.setItem('user', JSON.stringify(user.value))
          showLogin.value = false
          ElMessage.success('登录成功')
          // 重置表单
          loginForm.username = ''
          loginForm.password = ''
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
      }
    }

    const handleRegister = async () => {
      try {
        const response = await axios.post('/users/register', registerForm)
        if (response.data.code === 200) {
          showRegister.value = false
          ElMessage.success('注册成功，请登录')
          // 重置表单
          Object.keys(registerForm).forEach(key => {
            registerForm[key] = ''
          })
        } else {
          ElMessage.error(response.data.message)
        }
      } catch (error) {
        ElMessage.error('注册失败')
      }
    }

    const logout = () => {
      user.value = null
      localStorage.removeItem('user')
      ElMessage.success('已退出登录')
    }

    onMounted(() => {
      // 检查本地存储中的用户信息
      const savedUser = localStorage.getItem('user')
      if (savedUser) {
        user.value = JSON.parse(savedUser)
      }
    })

    return {
      user,
      showLogin,
      showRegister,
      loginForm,
      registerForm,
      handleLogin,
      handleRegister,
      logout
    }
  }
}
</script>

<style>
#app {
  font-family: 'Avenir', Helvetica, Arial, sans-serif;
  min-height: 100vh;
}

.layout-container {
  min-height: 100vh;
}

.header {
  background-color: #409eff;
  color: white;
  padding: 0;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.logo h2 {
  margin: 0;
  color: white;
}

.nav-menu {
  display: flex;
  gap: 20px;
}

.nav-item {
  color: white;
  text-decoration: none;
  padding: 10px 15px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.nav-item:hover {
  background-color: rgba(255, 255, 255, 0.1);
}

.nav-item.router-link-active {
  background-color: rgba(255, 255, 255, 0.2);
}

.user-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.main {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.footer {
  background-color: #f5f5f5;
  text-align: center;
  padding: 20px;
  border-top: 1px solid #e0e0e0;
}

.footer p {
  margin: 0;
  color: #666;
}
</style>
