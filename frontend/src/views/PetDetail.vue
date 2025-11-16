<template>
  <div class="pet-detail">
    <div v-if="loading" class="loading">
      <el-skeleton :rows="5" animated />
    </div>
    
    <div v-else-if="pet" class="pet-content">
      <el-row :gutter="30">
        <el-col :span="12">
          <div class="pet-images">
            <el-image
              :src="pet.photos || '/default-pet.jpg'"
              :alt="pet.name"
              fit="cover"
              class="main-image"
            />
          </div>
        </el-col>
        
        <el-col :span="12">
          <div class="pet-info">
            <div class="pet-header">
              <h1>{{ pet.name }}</h1>
              <el-tag v-if="pet.status === 1" type="success" size="large">待领养</el-tag>
              <el-tag v-else-if="pet.status === 2" type="warning" size="large">已预约</el-tag>
              <el-tag v-else type="info" size="large">已领养</el-tag>
            </div>
            
            <div class="pet-basic-info">
              <div class="info-row">
                <span class="label">类型：</span>
                <el-tag>{{ pet.type }}</el-tag>
              </div>
              <div class="info-row">
                <span class="label">品种：</span>
                <span>{{ pet.breed || '混血' }}</span>
              </div>
              <div class="info-row">
                <span class="label">年龄：</span>
                <span>{{ pet.age }}个月</span>
              </div>
              <div class="info-row">
                <span class="label">性别：</span>
                <span>{{ pet.gender === 1 ? '雄性' : '雌性' }}</span>
              </div>
              <div class="info-row">
                <span class="label">颜色：</span>
                <span>{{ pet.color }}</span>
              </div>
              <div class="info-row">
                <span class="label">体重：</span>
                <span>{{ pet.weight }}kg</span>
              </div>
              <div class="info-row">
                <span class="label">健康状况：</span>
                <span>{{ pet.healthStatus }}</span>
              </div>
            </div>
            
            <div class="pet-health">
              <h3>健康信息</h3>
              <div class="health-tags">
                <el-tag v-if="pet.vaccination" type="success">已疫苗</el-tag>
                <el-tag v-else type="danger">未疫苗</el-tag>
                <el-tag v-if="pet.sterilization" type="success">已绝育</el-tag>
                <el-tag v-else type="warning">未绝育</el-tag>
              </div>
            </div>
            
            <div class="pet-location">
              <h3>位置信息</h3>
              <p><el-icon><Location /></el-icon> {{ pet.location }}</p>
            </div>
            
            <div class="contact-info">
              <h3>联系方式</h3>
              <p v-if="pet.contactPhone">
                <el-icon><Phone /></el-icon> {{ pet.contactPhone }}
              </p>
              <p v-if="pet.contactWechat">
                <el-icon><ChatDotRound /></el-icon> 微信：{{ pet.contactWechat }}
              </p>
            </div>
            
            <div class="action-buttons">
              <el-button type="primary" size="large" @click="showAdoptionDialog = true" v-if="pet.status === 1">
                <el-icon><Heart /></el-icon>
                申请领养
              </el-button>
              <el-button @click="$router.go(-1)">
                <el-icon><ArrowLeft /></el-icon>
                返回
              </el-button>
            </div>
          </div>
        </el-col>
      </el-row>
      
      <div class="pet-description">
        <h3>详细描述</h3>
        <p>{{ pet.description || '暂无详细描述' }}</p>
      </div>
    </div>
    
    <div v-else class="not-found">
      <el-result icon="warning" title="宠物不存在" sub-title="您要查看的宠物信息不存在或已被删除">
        <template #extra>
          <el-button type="primary" @click="$router.push('/pets')">返回宠物列表</el-button>
        </template>
      </el-result>
    </div>

    <!-- 领养申请对话框 -->
    <el-dialog v-model="showAdoptionDialog" title="申请领养" width="500px">
      <el-form :model="adoptionForm" label-width="100px">
        <el-form-item label="申请人姓名" required>
          <el-input v-model="adoptionForm.applicantName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="联系电话" required>
          <el-input v-model="adoptionForm.applicantPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="微信号">
          <el-input v-model="adoptionForm.applicantWechat" placeholder="请输入微信号" />
        </el-form-item>
        <el-form-item label="居住地址" required>
          <el-input v-model="adoptionForm.applicantAddress" type="textarea" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="养宠经验">
          <el-input v-model="adoptionForm.experience" type="textarea" placeholder="请描述您的养宠经验" />
        </el-form-item>
        <el-form-item label="领养原因" required>
          <el-input v-model="adoptionForm.reason" type="textarea" placeholder="请说明您的领养原因" />
        </el-form-item>
        <el-form-item label="居住条件">
          <el-input v-model="adoptionForm.livingCondition" type="textarea" placeholder="请描述您的居住条件" />
        </el-form-item>
        <el-form-item label="家庭成员">
          <el-input v-model="adoptionForm.familyMembers" type="textarea" placeholder="请介绍家庭成员情况" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAdoptionDialog = false">取消</el-button>
        <el-button type="primary" @click="submitAdoption">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { Location, Phone, ChatDotRound, Heart, ArrowLeft } from '@element-plus/icons-vue'

export default {
  name: 'PetDetail',
  components: {
    Location,
    Phone,
    ChatDotRound,
    Heart,
    ArrowLeft
  },
  setup() {
    const route = useRoute()
    const router = useRouter()
    const pet = ref(null)
    const loading = ref(true)
    const showAdoptionDialog = ref(false)
    
    const adoptionForm = reactive({
      petId: null,
      applicantName: '',
      applicantPhone: '',
      applicantWechat: '',
      applicantAddress: '',
      experience: '',
      reason: '',
      livingCondition: '',
      familyMembers: ''
    })

    const fetchPetDetail = async () => {
      try {
        const petId = route.params.id
        const response = await axios.get(`/pets/${petId}`)
        if (response.data.code === 200) {
          pet.value = response.data.data
          adoptionForm.petId = petId
        } else {
          ElMessage.error(response.data.message)
        }
      } catch (error) {
        console.error('获取宠物详情失败:', error)
        ElMessage.error('获取宠物详情失败')
      } finally {
        loading.value = false
      }
    }

    const submitAdoption = async () => {
      try {
        // 检查必填字段
        if (!adoptionForm.applicantName || !adoptionForm.applicantPhone || 
            !adoptionForm.applicantAddress || !adoptionForm.reason) {
          ElMessage.warning('请填写所有必填项')
          return
        }
        
        // 检查用户是否登录
        const user = JSON.parse(localStorage.getItem('user') || '{}')
        if (!user.id) {
          ElMessage.warning('请先登录')
          return
        }
        
        // 设置用户ID
        adoptionForm.userId = user.id
        
        // 调用领养申请API
        const response = await axios.post('/adoption/apply', adoptionForm)
        if (response.data.code === 200) {
          ElMessage.success('申请提交成功！我们会尽快审核您的申请。')
          showAdoptionDialog.value = false
          
          // 重新获取宠物信息以更新状态
          await fetchPetDetail()
          
          // 重置表单
          Object.keys(adoptionForm).forEach(key => {
            if (key !== 'petId' && key !== 'userId') {
              adoptionForm[key] = ''
            }
          })
        } else {
          ElMessage.error(response.data.message)
        }
        
      } catch (error) {
        console.error('提交申请失败:', error)
        ElMessage.error('提交申请失败，请稍后重试')
      }
    }

    onMounted(() => {
      fetchPetDetail()
    })

    return {
      pet,
      loading,
      showAdoptionDialog,
      adoptionForm,
      submitAdoption
    }
  }
}
</script>

<style scoped>
.pet-detail {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.loading {
  padding: 40px;
}

.pet-content {
  background: white;
  border-radius: 10px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
}

.pet-images {
  text-align: center;
}

.main-image {
  width: 100%;
  height: 400px;
  border-radius: 10px;
  box-shadow: 0 4px 15px rgba(0,0,0,0.1);
}

.pet-info {
  padding-left: 20px;
}

.pet-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 2px solid #f0f0f0;
}

.pet-header h1 {
  margin: 0;
  color: #333;
  font-size: 2.2em;
}

.pet-basic-info {
  margin-bottom: 20px;
}

.info-row {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  font-size: 1.1em;
}

.label {
  font-weight: bold;
  color: #666;
  min-width: 80px;
  margin-right: 10px;
}

.pet-health, .pet-location, .contact-info {
  margin-bottom: 20px;
}

.pet-health h3, .pet-location h3, .contact-info h3 {
  color: #409eff;
  margin-bottom: 10px;
  font-size: 1.2em;
}

.health-tags {
  display: flex;
  gap: 10px;
}

.pet-location p, .contact-info p {
  margin: 8px 0;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 1.05em;
}

.action-buttons {
  margin-top: 30px;
  display: flex;
  gap: 15px;
}

.pet-description {
  margin-top: 30px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.pet-description h3 {
  color: #333;
  margin-bottom: 15px;
}

.pet-description p {
  line-height: 1.6;
  color: #666;
  font-size: 1.05em;
}

.not-found {
  padding: 40px 0;
}
</style>
