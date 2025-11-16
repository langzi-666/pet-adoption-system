<template>
  <div class="publish-pet">
    <div class="page-header">
      <h1>发布宠物信息</h1>
      <p>帮助流浪小动物找到温暖的家</p>
    </div>

    <el-form :model="petForm" :rules="rules" ref="petFormRef" label-width="120px" class="pet-form">
      <el-card class="form-card">
        <template #header>
          <h3>基本信息</h3>
        </template>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="宠物名字" prop="name">
              <el-input v-model="petForm.name" placeholder="请输入宠物名字" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="宠物类型" prop="type">
              <el-select v-model="petForm.type" placeholder="请选择宠物类型">
                <el-option label="猫" value="猫" />
                <el-option label="狗" value="狗" />
                <el-option label="兔子" value="兔子" />
                <el-option label="仓鼠" value="仓鼠" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="品种">
              <el-input v-model="petForm.breed" placeholder="请输入品种，如：橘猫、金毛等" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="年龄" prop="age">
              <el-input-number v-model="petForm.age" :min="0" :max="300" placeholder="月龄" />
              <span style="margin-left: 10px;">个月</span>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="petForm.gender">
                <el-radio :label="1">雄性</el-radio>
                <el-radio :label="0">雌性</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="颜色">
              <el-input v-model="petForm.color" placeholder="请输入颜色" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="体重">
              <el-input-number v-model="petForm.weight" :min="0" :precision="1" placeholder="公斤" />
              <span style="margin-left: 10px;">kg</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="健康状况">
              <el-input v-model="petForm.healthStatus" placeholder="如：健康、轻微外伤等" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-card>

      <el-card class="form-card">
        <template #header>
          <h3>健康信息</h3>
        </template>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="疫苗情况">
              <el-radio-group v-model="petForm.vaccination">
                <el-radio :label="1">已疫苗</el-radio>
                <el-radio :label="0">未疫苗</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="绝育情况">
              <el-radio-group v-model="petForm.sterilization">
                <el-radio :label="1">已绝育</el-radio>
                <el-radio :label="0">未绝育</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
      </el-card>

      <el-card class="form-card">
        <template #header>
          <h3>详细描述</h3>
        </template>
        
        <el-form-item label="宠物描述">
          <el-input 
            v-model="petForm.description" 
            type="textarea" 
            :rows="4" 
            placeholder="请详细描述宠物的性格、习性、特点等，有助于找到合适的领养人"
          />
        </el-form-item>
      </el-card>

      <el-card class="form-card">
        <template #header>
          <h3>联系信息</h3>
        </template>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所在地区" prop="location">
              <el-input v-model="petForm.location" placeholder="请输入所在城市或地区" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="petForm.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="微信号">
          <el-input v-model="petForm.contactWechat" placeholder="请输入微信号（选填）" />
        </el-form-item>
      </el-card>

      <div class="form-actions">
        <el-button @click="resetForm">重置</el-button>  
        <el-button type="primary" @click="submitForm" :loading="submitLoading">发布信息</el-button>
      </div>
    </el-form>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

export default {
  name: 'PublishPet',
  setup() {
    const router = useRouter()
    const submitLoading = ref(false)
    const petFormRef = ref(null)
    
    const petForm = reactive({
      name: '',
      type: '',
      breed: '',
      age: null,
      gender: 1,
      color: '',
      weight: null,
      healthStatus: '健康',
      vaccination: 0,
      sterilization: 0,
      description: '',
      location: '',
      contactPhone: '',
      contactWechat: '',
      createdBy: null
    })
    
    const rules = {
      name: [
        { required: true, message: '请输入宠物名字', trigger: 'blur' }
      ],
      type: [
        { required: true, message: '请选择宠物类型', trigger: 'change' }
      ],
      age: [
        { required: true, message: '请输入宠物年龄', trigger: 'blur' },
        { type: 'number', min: 0, message: '年龄不能小于0', trigger: 'blur' }
      ],
      location: [
        { required: true, message: '请输入所在地区', trigger: 'blur' }
      ],
      contactPhone: [
        { required: true, message: '请输入联系电话', trigger: 'blur' },
        { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
      ]
    }

    const submitForm = async () => {
      if (!petFormRef.value) return
      
      try {
        await petFormRef.value.validate()
        
        // 检查用户是否登录
        const user = JSON.parse(localStorage.getItem('user') || '{}')
        if (!user.id) {
          ElMessage.warning('请先登录后再发布')
          return
        }
        
        petForm.createdBy = user.id
        
        submitLoading.value = true
        const response = await axios.post('/pets', petForm)
        
        if (response.data.code === 200) {
          ElMessage.success('发布成功！')
          router.push('/pets')
        } else {
          ElMessage.error(response.data.message)
        }
        
      } catch (error) {
        if (error.response) {
          ElMessage.error(error.response.data.message || '发布失败')
        } else {
          ElMessage.error('发布失败，请检查网络连接')
        }
      } finally {
        submitLoading.value = false
      }
    }

    const resetForm = () => {
      if (!petFormRef.value) return
      petFormRef.value.resetFields()
    }

    return {
      petForm,
      rules,
      petFormRef,
      submitLoading,
      submitForm,
      resetForm
    }
  }
}
</script>

<style scoped>
.publish-pet {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
}

.page-header h1 {
  color: #333;
  margin-bottom: 10px;
}

.page-header p {
  color: #666;
  font-size: 1.1em;
}

.pet-form {
  background: white;
}

.form-card {
  margin-bottom: 20px;
}

.form-card h3 {
  margin: 0;
  color: #409eff;
}

.form-actions {
  text-align: center;
  padding: 30px 0;
}

.form-actions .el-button {
  min-width: 120px;
  margin: 0 10px;
}

.el-input-number {
  width: 120px;
}

.el-select {
  width: 100%;
}
</style>
