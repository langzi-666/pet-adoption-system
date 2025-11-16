<template>
  <div class="home">
    <!-- 轮播图区域 -->
    <el-carousel height="400px" class="banner">
      <el-carousel-item>
        <div class="banner-content">
          <h1>给它们一个温暖的家</h1>
          <p>每一个小生命都值得被爱护和关怀</p>
          <el-button type="primary" size="large" @click="$router.push('/pets')">
            开始领养
          </el-button>
        </div>
      </el-carousel-item>
      <el-carousel-item>
        <div class="banner-content banner-2">
          <h1>爱心领养，责任同行</h1>
          <p>给流浪的小动物一个家，给自己一份温暖</p>
          <el-button type="primary" size="large" @click="$router.push('/pets')">
            查看宠物
          </el-button>
        </div>
      </el-carousel-item>
    </el-carousel>

    <!-- 数据统计 -->
    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card">
            <el-icon class="stat-icon"><Star /></el-icon>
            <h3>156</h3>
            <p>成功领养</p>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <el-icon class="stat-icon"><User /></el-icon>
            <h3>89</h3>
            <p>等待领养</p>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <el-icon class="stat-icon"><Heart /></el-icon>
            <h3>245</h3>
            <p>注册用户</p>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <el-icon class="stat-icon"><Medal /></el-icon>
            <h3>12</h3>
            <p>合作机构</p>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 最新宠物 -->
    <div class="latest-pets">
      <h2>最新发布</h2>
      <el-row :gutter="20" v-loading="loading">
        <el-col :span="6" v-for="pet in latestPets" :key="pet.id">
          <el-card class="pet-card" @click="$router.push(`/pets/${pet.id}`)">
            <div class="pet-image">
              <img :src="pet.photos || '/default-pet.jpg'" :alt="pet.name" />
            </div>
            <div class="pet-info">
              <h4>{{ pet.name }}</h4>
              <p><el-tag>{{ pet.type }}</el-tag> {{ pet.breed }}</p>
              <p class="pet-age">{{ pet.age }}个月 · {{ pet.gender === 1 ? '雄性' : '雌性' }}</p>
              <p class="pet-location">📍 {{ pet.location }}</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 领养流程 -->
    <div class="process-section">
      <h2>领养流程</h2>
      <el-steps :active="4" align-center>
        <el-step title="浏览宠物" description="选择心仪的小伙伴" icon="Search" />
        <el-step title="提交申请" description="填写详细的申请信息" icon="Edit" />
        <el-step title="等待审核" description="我们会仔细审核您的申请" icon="Clock" />
        <el-step title="完成领养" description="带您的新朋友回家" icon="House" />
      </el-steps>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { Star, User, Heart, Medal } from '@element-plus/icons-vue'

export default {
  name: 'Home',
  components: {
    Star,
    User,
    Heart,
    Medal
  },
  setup() {
    const latestPets = ref([])
    const loading = ref(false)

    const fetchLatestPets = async () => {
      loading.value = true
      try {
        const response = await axios.get('/pets/list', {
          params: { current: 1, size: 4 }
        })
        if (response.data.code === 200) {
          latestPets.value = response.data.data.records || []
        }
      } catch (error) {
        console.error('获取最新宠物失败:', error)
      } finally {
        loading.value = false
      }
    }

    onMounted(() => {
      fetchLatestPets()
    })

    return {
      latestPets,
      loading
    }
  }
}
</script>

<style scoped>
.home {
  margin: -20px;
}

.banner {
  margin-bottom: 40px;
}

.banner-content {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  text-align: center;
}

.banner-2 {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.banner-content h1 {
  font-size: 3em;
  margin-bottom: 20px;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.3);
}

.banner-content p {
  font-size: 1.2em;
  margin-bottom: 30px;
  opacity: 0.9;
}

.stats-section {
  padding: 40px 20px;
  background-color: #f8f9fa;
  margin-bottom: 40px;
}

.stat-card {
  text-align: center;
  padding: 30px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-icon {
  font-size: 3em;
  color: #409eff;
  margin-bottom: 10px;
}

.stat-card h3 {
  font-size: 2.5em;
  color: #409eff;
  margin: 10px 0;
}

.stat-card p {
  color: #666;
  font-size: 1.1em;
}

.latest-pets {
  padding: 0 20px 40px;
}

.latest-pets h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.pet-card {
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 20px;
}

.pet-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0,0,0,0.15);
}

.pet-image {
  height: 200px;
  overflow: hidden;
  border-radius: 8px;
}

.pet-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.pet-info {
  padding: 15px;
}

.pet-info h4 {
  margin: 0 0 10px 0;
  color: #333;
}

.pet-age {
  color: #666;
  font-size: 0.9em;
}

.pet-location {
  color: #999;
  font-size: 0.9em;
  margin: 5px 0 0 0;
}

.process-section {
  padding: 40px 20px;
  background-color: #f8f9fa;
}

.process-section h2 {
  text-align: center;
  margin-bottom: 40px;
  color: #333;
}

.el-steps {
  max-width: 800px;
  margin: 0 auto;
}
</style>
