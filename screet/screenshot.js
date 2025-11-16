import puppeteer from 'puppeteer'
import fs from 'fs'
import path from 'path'
import { fileURLToPath } from 'url'

const __filename = fileURLToPath(import.meta.url)
const __dirname = path.dirname(__filename)

// 配置
const BASE_URL = 'http://localhost:8081'
const API_BASE_URL = 'http://localhost:8080/api'
const OUTPUT_DIR = path.join(__dirname, 'docs')
const SCREENSHOT_OPTIONS = {
  fullPage: true,
  type: 'png'
}

// 确保输出目录存在
if (!fs.existsSync(OUTPUT_DIR)) {
  fs.mkdirSync(OUTPUT_DIR, { recursive: true })
}

// 需要截图的公开页面列表
const publicPages = [
  { path: '/', name: '首页' },
  { path: '/pets', name: '宠物列表' },
  { path: '/about', name: '关于页面' }
]

// 需要登录后才能访问的页面
const authenticatedPages = [
  { path: '/publish', name: '发布宠物' }
]

// 管理员页面（需要管理员权限）
const adminPages = [
  { path: '/admin', name: '管理员页面' }
]

/**
 * 等待页面加载完成
 */
async function waitForPageLoad(page) {
  // 等待页面基本元素加载
  await page.waitForSelector('body', { timeout: 10000 })
  
  // 等待Vue应用加载
  await page.waitForFunction(
    () => document.readyState === 'complete',
    { timeout: 10000 }
  )
  
  // 额外等待一下，确保动态内容加载
  await page.waitForTimeout(2000)
}

/**
 * 获取第一个宠物ID（用于详情页截图）
 */
async function getFirstPetId() {
  try {
    const response = await fetch(`${API_BASE_URL}/pets/list?current=1&size=1`)
    const data = await response.json()
    if (data.code === 200 && data.data && data.data.records && data.data.records.length > 0) {
      return data.data.records[0].id
    }
  } catch (error) {
    console.warn('获取宠物ID失败:', error.message)
  }
  return null
}

/**
 * 截图单个页面
 */
async function screenshotPage(browser, url, filename, description) {
  try {
    console.log(`正在截图: ${description} (${url})`)
    const page = await browser.newPage()
    
    // 设置视口大小
    await page.setViewport({
      width: 1920,
      height: 1080,
      deviceScaleFactor: 1
    })
    
    // 访问页面
    await page.goto(url, {
      waitUntil: 'networkidle2',
      timeout: 30000
    })
    
    // 等待页面加载
    await waitForPageLoad(page)
    
    // 截图
    const filepath = path.join(OUTPUT_DIR, filename)
    await page.screenshot({
      path: filepath,
      ...SCREENSHOT_OPTIONS
    })
    
    console.log(`✓ 已保存: ${filename}`)
    await page.close()
    
    return { success: true, filename, description }
  } catch (error) {
    console.error(`✗ 截图失败 ${description}:`, error.message)
    return { success: false, filename, description, error: error.message }
  }
}

/**
 * 登录（如果需要）
 */
async function login(page, username, password) {
  try {
    await page.goto(`${BASE_URL}/`, {
      waitUntil: 'networkidle2',
      timeout: 30000
    })
    
    await waitForPageLoad(page)
    
    // 等待登录按钮出现（在导航栏中）
    await page.waitForTimeout(1000)
    
    // 查找并点击登录按钮 - 使用XPath查找包含"登录"文本的按钮
    try {
      const [loginButton] = await page.$x("//button[contains(text(), '登录')]")
      if (loginButton) {
        await loginButton.click()
        await page.waitForTimeout(1000) // 等待对话框打开
      } else {
        // 备用方法：通过类名查找
        const buttons = await page.$$('.el-button')
        for (const btn of buttons) {
          const text = await page.evaluate(el => el.textContent, btn)
          if (text && text.includes('登录')) {
            await btn.click()
            await page.waitForTimeout(1000)
            break
          }
        }
      }
    } catch (error) {
      console.warn('查找登录按钮时出错:', error.message)
      throw error
    }
    
    // 等待登录对话框出现
    await page.waitForSelector('.el-dialog', { timeout: 5000 })
    await page.waitForSelector('.el-input__inner', { timeout: 5000 })
    
    // 填写用户名 - Element Plus 输入框
    const usernameInputs = await page.$$('.el-input__inner')
    if (usernameInputs.length > 0) {
      await usernameInputs[0].click({ clickCount: 3 }) // 选中所有文本
      await usernameInputs[0].type(username, { delay: 100 })
    }
    
    // 填写密码
    const passwordInputs = await page.$$('input[type="password"]')
    if (passwordInputs.length > 0) {
      await passwordInputs[0].click({ clickCount: 3 })
      await passwordInputs[0].type(password, { delay: 100 })
    }
    
    // 点击登录按钮（对话框中的提交按钮）
    await page.waitForTimeout(500) // 等待输入完成
    
    // 查找对话框中的主要按钮（登录按钮）
    const submitButtons = await page.$$('.el-dialog .el-button--primary')
    if (submitButtons.length > 0) {
      await submitButtons[0].click()
    } else {
      // 备用方法：通过文本查找
      const [submitBtn] = await page.$x("//button[contains(text(), '登录')]")
      if (submitBtn) await submitBtn.click()
    }
    
    // 等待登录完成（对话框关闭）
    await page.waitForFunction(
      () => !document.querySelector('.el-dialog') || document.querySelector('.el-dialog').style.display === 'none',
      { timeout: 10000 }
    ).catch(() => {})
    
    await page.waitForTimeout(2000) // 额外等待
    
    // 检查是否登录成功（检查localStorage中是否有user）
    const userInfo = await page.evaluate(() => {
      return localStorage.getItem('user')
    })
    
    if (userInfo) {
      console.log('✓ 登录成功')
      return true
    } else {
      throw new Error('登录后未找到用户信息')
    }
  } catch (error) {
    console.error('✗ 登录失败:', error.message)
    return false
  }
}

/**
 * 检测系统 Chrome 路径
 */
function findSystemChrome() {
  const possiblePaths = [
    'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe',
    'C:\\Program Files (x86)\\Google\\Chrome\\Application\\chrome.exe',
    process.env.LOCALAPPDATA + '\\Google\\Chrome\\Application\\chrome.exe',
    process.env.PROGRAMFILES + '\\Google\\Chrome\\Application\\chrome.exe',
    process.env['PROGRAMFILES(X86)'] + '\\Google\\Chrome\\Application\\chrome.exe'
  ]
  
  for (const chromePath of possiblePaths) {
    if (chromePath && fs.existsSync(chromePath)) {
      return chromePath
    }
  }
  return null
}

/**
 * 主函数
 */
async function main() {
  console.log('开始截图任务...')
  console.log(`前端地址: ${BASE_URL}`)
  console.log(`后端API地址: ${API_BASE_URL}`)
  console.log(`输出目录: ${OUTPUT_DIR}\n`)
  
  // 检测浏览器路径
  const systemChrome = findSystemChrome()
  const launchOptions = {
    headless: 'new',
    args: ['--no-sandbox', '--disable-setuid-sandbox']
  }
  
  if (systemChrome) {
    console.log(`使用系统 Chrome: ${systemChrome}\n`)
    launchOptions.executablePath = systemChrome
  } else {
    console.log('使用 Puppeteer 自带的 Chrome\n')
  }
  
  // 启动浏览器（使用新的 headless 模式）
  const browser = await puppeteer.launch(launchOptions)
  
  const results = []
  
  try {
    // 检查前端服务是否运行（通过访问首页）
    console.log('检查前端服务...')
    const testPage = await browser.newPage()
    try {
      await testPage.goto(BASE_URL, { waitUntil: 'networkidle2', timeout: 10000 })
      console.log('✓ 前端服务运行正常\n')
      await testPage.close()
    } catch (error) {
      await testPage.close()
      await browser.close()
      console.error(`✗ 前端服务未运行: ${error.message}`)
      console.log('\n提示: 请确保前端服务正在运行:')
      console.log('  cd frontend')
      console.log('  npm run serve')
      process.exit(1)
    }
    
    // 1. 截图公开页面
    console.log('=== 截图公开页面 ===')
    for (const page of publicPages) {
      const url = `${BASE_URL}${page.path}`
      const filename = `${page.name.replace(/\s+/g, '_')}.png`
      const result = await screenshotPage(browser, url, filename, page.name)
      results.push(result)
    }
    
    // 2. 截图宠物详情页（需要先获取一个宠物ID）
    console.log('\n=== 截图宠物详情页 ===')
    const petId = await getFirstPetId()
    if (petId) {
      const url = `${BASE_URL}/pets/${petId}`
      const filename = '宠物详情.png'
      const result = await screenshotPage(browser, url, filename, '宠物详情')
      results.push(result)
    } else {
      console.log('⚠ 未找到宠物数据，跳过宠物详情页截图')
    }
    
    // 3. 截图需要登录的页面（可选）
    console.log('\n=== 截图需要登录的页面 ===')
    console.log('提示: 这些页面需要登录，如果登录失败将跳过')
    
    // 尝试登录（使用环境变量或默认值）
    const username = process.env.SCREENSHOT_USERNAME || 'user1'
    const password = process.env.SCREENSHOT_PASSWORD || '123456'
    
    const loginPage = await browser.newPage()
    const loginSuccess = await login(loginPage, username, password)
    
    if (loginSuccess) {
      // 保持登录状态，使用同一个页面
      for (const page of authenticatedPages) {
        const url = `${BASE_URL}${page.path}`
        const filename = `${page.name.replace(/\s+/g, '_')}.png`
        const result = await screenshotPage(browser, url, filename, page.name)
        results.push(result)
      }
    } else {
      console.log('跳过需要登录的页面（登录失败）')
    }
    await loginPage.close()
    
    // 4. 截图管理员页面（需要管理员权限）
    console.log('\n=== 截图管理员页面 ===')
    const adminUsername = process.env.SCREENSHOT_ADMIN_USERNAME || 'admin'
    const adminPassword = process.env.SCREENSHOT_ADMIN_PASSWORD || '123456'
    
    const adminLoginPage = await browser.newPage()
    const adminLoginSuccess = await login(adminLoginPage, adminUsername, adminPassword)
    
    if (adminLoginSuccess) {
      for (const page of adminPages) {
        const url = `${BASE_URL}${page.path}`
        const filename = `${page.name.replace(/\s+/g, '_')}.png`
        const result = await screenshotPage(browser, url, filename, page.name)
        results.push(result)
      }
    } else {
      console.log('跳过管理员页面（管理员登录失败）')
    }
    await adminLoginPage.close()
    
    // 生成截图报告
    const successCount = results.filter(r => r.success).length
    const failCount = results.filter(r => !r.success).length
    
    console.log('\n=== 截图完成 ===')
    console.log(`成功: ${successCount} 个`)
    console.log(`失败: ${failCount} 个`)
    console.log(`输出目录: ${OUTPUT_DIR}`)
    
    if (failCount > 0) {
      console.log('\n失败的页面:')
      results.filter(r => !r.success).forEach(r => {
        console.log(`  - ${r.description}: ${r.error}`)
      })
    }
    
  } finally {
    await browser.close()
  }
}

// 运行主函数
main().catch(error => {
  console.error('发生错误:', error)
  process.exit(1)
})
