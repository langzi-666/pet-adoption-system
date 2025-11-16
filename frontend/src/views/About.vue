<template>
  <div class="about">
    <div class="about-header">
      <h1>关于我们</h1>
      <p>让每个小生命都有温暖的家</p>
    </div>
    
    <div class="about-content">
      <el-row :gutter="40">
        <el-col :span="12">
          <div class="about-text">
            <h2>我们的使命</h2>
            <p>
              宠物领养系统致力于为流浪动物寻找温暖的家庭，促进人与动物和谐共处。
              我们相信每一个小生命都值得被关爱，每一个家庭都能因为宠物的陪伴而更加温暖。
            </p>
            
            <h2>我们的服务</h2>
            <ul>
              <li>🏠 提供全面的宠物信息展示平台</li>
              <li>❤️ 严格的领养申请审核流程</li>
              <li>🔍 便捷的宠物搜索和筛选功能</li>
              <li>📱 用户友好的在线申请系统</li>
              <li>🤝 专业的领养指导和售后服务</li>
            </ul>
            
            <h2>加入我们</h2>
            <p>
              如果您热爱动物，愿意为流浪动物贡献一份力量，欢迎加入我们的志愿者团队。
              您可以通过以下方式参与：
            </p>
            <ul>
              <li>成为领养家庭，给小动物一个家</li>
              <li>成为志愿者，帮助照顾和救助动物</li>
              <li>传播爱心，向更多人宣传动物保护理念</li>
            </ul>
          </div>
        </el-col>
        
        <el-col :span="12">
          <div class="about-stats">
            <h2>我们的成就</h2>
            <div class="stats-grid">
              <div class="stat-item">
                <h3>156+</h3>
                <p>成功领养案例</p>
              </div>
              <div class="stat-item">
                <h3>89</h3>
                <p>等待领养宠物</p>
              </div>
              <div class="stat-item">
                <h3>245+</h3>
                <p>注册用户</p>
              </div>
              <div class="stat-item">
                <h3>12</h3>
                <p>合作救助机构</p>
              </div>
            </div>
            
            <div class="contact-info">
              <h2>联系我们</h2>
              <div class="contact-item">
                <el-icon><Phone /></el-icon>
                <span>热线电话：400-123-4567</span>
              </div>
              <div class="contact-item">
                <el-icon><Message /></el-icon>
                <span>邮箱：info@petadoption.com</span>
              </div>
              <div class="contact-item">
                <el-icon><Location /></el-icon>
                <span>地址：北京市朝阳区宠物爱心街123号</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script>
import { Phone, Message, Location } from '@element-plus/icons-vue'

export default {
  name: 'About',
  components: {
    Phone,
    Message,
    Location
  }
}
</script>

<style scoped>
.about {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.about-header {
  text-align: center;
  margin-bottom: 40px;
}

.about-header h1 {
  color: #333;
  margin-bottom: 10px;
}

.about-header p {
  color: #666;
  font-size: 1.1em;
}

.about-content {
  line-height: 1.6;
}

.about-text h2 {
  color: #409eff;
  margin: 30px 0 15px 0;
}

.about-text p {
  color: #666;
  margin-bottom: 20px;
}

.about-text ul {
  color: #666;
  padding-left: 20px;
}

.about-text li {
  margin-bottom: 8px;
}

.about-stats {
  background: #f8f9fa;
  padding: 30px;
  border-radius: 10px;
}

.about-stats h2 {
  color: #409eff;
  margin-bottom: 20px;
  text-align: center;
}

.stats-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 30px;
}

.stat-item {
  text-align: center;
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.stat-item h3 {
  font-size: 2em;
  color: #409eff;
  margin: 0 0 5px 0;
}

.stat-item p {
  color: #666;
  margin: 0;
}

.contact-info h2 {
  color: #409eff;
  margin-bottom: 20px;
}

.contact-item {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
  color: #666;
}

.contact-item .el-icon {
  margin-right: 10px;
  color: #409eff;
}
</style>
