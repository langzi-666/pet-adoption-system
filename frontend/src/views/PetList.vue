<template>
  <div class="pet-list">
    <h1>宠物领养</h1>
    
    <!-- 搜索筛选区域 -->
    <div class="filter-section">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-select v-model="filters.type" placeholder="选择宠物类型" clearable @change="fetchPets">
            <el-option label="全部" value="" />
            <el-option label="猫" value="猫" />
            <el-option label="狗" value="狗" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-input v-model="filters.location" placeholder="输入地区" clearable @change="fetchPets" />
        </el-col>
        <el-col :span="6">
          <el-button type="primary" @click="fetchPets">搜索</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-col>
      </el-row>
    </div>

    <!-- 宠物列表 -->
    <div class="pets-grid" v-loading="loading">
      <el-row :gutter="20">
        <el-col :span="8" v-for="pet in pets" :key="pet.id">
          <el-card class="pet-card" @click="viewPetDetail(pet.id)">
            <div class="pet-image">
              <img :src="pet.photos || '/default-pet.jpg'" :alt="pet.name" />
              <div class="pet-status">
                <el-tag v-if="pet.status === 1" type="success">待领养</el-tag>
                <el-tag v-else-if="pet.status === 2" type="warning">已预约</el-tag>
                <el-tag v-else type="info">已领养</el-tag>
              </div>
            </div>
            <div class="pet-info">
              <h3>{{ pet.name }}</h3>
              <div class="pet-basic">
                <el-tag class="pet-tag">{{ pet.type }}</el-tag>
                <span class="pet-breed">{{ pet.breed }}</span>
              </div>
              <div class="pet-details">
                <p><el-icon><Calendar /></el-icon> {{ pet.age }}个月</p>
                <p><el-icon><Male /></el-icon> {{ pet.gender === 1 ? '雄性' : '雌性' }}</p>
                <p><el-icon><ScaleToOriginal /></el-icon> {{ pet.weight }}kg</p>
              </div>
              <div class="pet-health">
                <el-tag v-if="pet.vaccination" type="success" size="small">已疫苗</el-tag>
                <el-tag v-if="pet.sterilization" type="success" size="small">已绝育</el-tag>
              </div>
              <p class="pet-location">
                <el-icon><Location /></el-icon> {{ pet.location }}
              </p>
              <p class="pet-description">{{ pet.description }}</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :page-sizes="[6, 12, 18, 24]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { Calendar, Male, ScaleToOriginal, Location } from '@element-plus/icons-vue'

export default {
  name: 'PetList',
  components: {
    Calendar,
    Male,
    ScaleToOriginal,
    Location
  },
  setup() {
    const router = useRouter()
    const pets = ref([])
    const loading = ref(false)
    
    const filters = reactive({
      type: '',
      location: ''
    })
    
    const pagination = reactive({
      current: 1,
      size: 12,
      total: 0
    })

    const fetchPets = async () => {
      loading.value = true
      try {
        const params = {
          current: pagination.current,
          size: pagination.size,
          ...filters
        }
        
        const response = await axios.get('/pets/list', { params })
        if (response.data.code === 200) {
          pets.value = response.data.data.records || []
          pagination.total = response.data.data.total || 0
        } else {
          ElMessage.error(response.data.message)
        }
      } catch (error) {
        ElMessage.error('获取宠物列表失败')
        console.error('获取宠物列表失败:', error)
      } finally {
        loading.value = false
      }
    }

    const resetFilters = () => {
      filters.type = ''
      filters.location = ''
      pagination.current = 1
      fetchPets()
    }

    const handleSizeChange = (size) => {
      pagination.size = size
      pagination.current = 1
      fetchPets()
    }

    const handleCurrentChange = (current) => {
      pagination.current = current
      fetchPets()
    }

    const viewPetDetail = (id) => {
      router.push(`/pets/${id}`)
    }

    onMounted(() => {
      fetchPets()
    })

    return {
      pets,
      loading,
      filters,
      pagination,
      fetchPets,
      resetFilters,
      handleSizeChange,
      handleCurrentChange,
      viewPetDetail
    }
  }
}
</script>

<style scoped>
.pet-list {
  padding: 20px;
}

.pet-list h1 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.filter-section {
  background: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 30px;
}

.pets-grid {
  margin-bottom: 30px;
}

.pet-card {
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 20px;
  height: 500px;
}

.pet-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0,0,0,0.15);
}

.pet-image {
  position: relative;
  height: 200px;
  overflow: hidden;
  border-radius: 8px;
}

.pet-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.pet-status {
  position: absolute;
  top: 10px;
  right: 10px;
}

.pet-info {
  padding: 15px;
}

.pet-info h3 {
  margin: 0 0 10px 0;
  color: #333;
  font-size: 1.2em;
}

.pet-basic {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.pet-tag {
  background: #409eff;
  color: white;
}

.pet-breed {
  color: #666;
  font-size: 0.9em;
}

.pet-details {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}

.pet-details p {
  margin: 0;
  font-size: 0.85em;
  color: #666;
  display: flex;
  align-items: center;
  gap: 4px;
}

.pet-health {
  margin-bottom: 10px;
}

.pet-health .el-tag {
  margin-right: 5px;
}

.pet-location {
  color: #999;
  font-size: 0.9em;
  margin: 5px 0;
  display: flex;
  align-items: center;
  gap: 4px;
}

.pet-description {
  color: #666;
  font-size: 0.9em;
  line-height: 1.4;
  margin: 10px 0 0 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.pagination {
  display: flex;
  justify-content: center;
  padding: 20px 0;
}
</style>
