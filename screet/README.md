# 宠物领养系统截图工具

这个工具用于自动截取整个宠物领养系统的各个页面，并将截图保存到 `docs` 目录。

## 使用方法

### 1. 安装依赖

```bash
cd screet
npm install
```

### 2. 启动服务

确保前端和后端服务都在运行：

**启动后端服务：**
```bash
cd ../backend
mvn spring-boot:run
```
后端服务默认运行在 `http://localhost:8080`

**启动前端服务：**
```bash
cd ../frontend
npm run serve
```
前端服务默认运行在 `http://localhost:8081`

### 3. 运行截图脚本

**Windows:**
```bash
cd screet
screenshot.bat
```

**或者直接运行：**
```bash
npm run screenshot
```

**或者：**
```bash
node screenshot.js
```

### 4. 使用自定义登录凭据（可选）

如果需要截图需要登录的页面，可以设置环境变量：

**Windows (CMD):**
```cmd
set SCREENSHOT_USERNAME=your_username
set SCREENSHOT_PASSWORD=your_password
npm run screenshot
```

**Windows (PowerShell):**
```powershell
$env:SCREENSHOT_USERNAME="your_username"
$env:SCREENSHOT_PASSWORD="your_password"
npm run screenshot
```

**Linux/Mac:**
```bash
SCREENSHOT_USERNAME=your_username SCREENSHOT_PASSWORD=your_password npm run screenshot
```

**管理员登录凭据：**
```cmd
set SCREENSHOT_ADMIN_USERNAME=admin
set SCREENSHOT_ADMIN_PASSWORD=123456
npm run screenshot
```

如果不设置，默认使用：
- 普通用户: `user1` / `123456`
- 管理员: `admin` / `123456`

## 截图说明

脚本会自动截取以下页面：

### 公开页面（无需登录）
- 首页 (`/`)
- 宠物列表 (`/pets`)
- 宠物详情 (`/pets/:id`) - 自动获取第一个宠物的ID
- 关于页面 (`/about`)

### 需要登录的页面
- 发布宠物 (`/publish`)

### 管理员页面（需要管理员权限）
- 管理员页面 (`/admin`)

## 输出

所有截图保存在 `docs` 目录中，文件名格式为：`页面名称.png`

例如：
- `首页.png`
- `宠物列表.png`
- `宠物详情.png`
- `发布宠物.png`
- `管理员页面.png`

## 注意事项

1. **确保服务运行**：前端服务（8081端口）和后端服务（8080端口）都必须正在运行
2. **数据库准备**：确保数据库中有测试数据，特别是至少有一个宠物记录（用于截图详情页）
3. **网络连接**：确保有网络连接（如果需要加载外部资源）
4. **截图时间**：截图可能需要一些时间，请耐心等待
5. **登录失败处理**：如果某些页面需要登录但登录失败，这些页面将被跳过
6. **Chrome浏览器**：脚本会自动检测并使用系统安装的Chrome浏览器，如果没有则使用Puppeteer自带的Chrome

## 故障排除

### 前端服务未运行
如果看到 "前端服务未运行" 的错误：
1. 检查前端服务是否在 `http://localhost:8081` 运行
2. 运行 `cd frontend && npm run serve` 启动前端服务

### 后端服务未运行
如果宠物详情页截图失败：
1. 检查后端服务是否在 `http://localhost:8080` 运行
2. 运行 `cd backend && mvn spring-boot:run` 启动后端服务

### 登录失败
如果登录相关页面截图失败：
1. 检查数据库中的用户数据是否存在
2. 使用环境变量设置正确的用户名和密码
3. 检查后端API是否正常工作

### Chrome浏览器问题
如果遇到Chrome相关错误：
1. 确保系统已安装Chrome浏览器
2. 或者运行 `npx puppeteer browsers install chrome` 安装Puppeteer自带的Chrome
