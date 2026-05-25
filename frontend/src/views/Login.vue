<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h1>教育质量评估与改进系统</h1>
        <p>基于大数据技术 · 贵州大学</p>
      </div>
      <el-form :model="form" :rules="rules" ref="formRef" size="large">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="请输入账号" prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码"
                    prefix-icon="Lock" show-password @keyup.enter="handleLogin" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" style="width:100%" :loading="loading" @click="handleLogin">
            登 录
          </el-button>
        </el-form-item>
        <div style="text-align:right;margin-top:-10px">
          <el-link type="primary" :underline="false" @click="registerVisible=true">没有账号？立即注册</el-link>
        </div>
      </el-form>
      <div class="login-hint">
        <el-tag type="info" size="small">测试账号（密码均为 123456）</el-tag>
        <div class="accounts">
          <span @click="quickLogin('admin')">管理员: admin</span>
          <span @click="quickLogin('teacher1')">教师: teacher1</span>
          <span @click="quickLogin('2022001')">学生: 2022001</span>
          <span @click="quickLogin('supervisor1')">督导: supervisor1</span>
        </div>
      </div>
    </div>

    <el-dialog v-model="registerVisible" title="用户注册" width="420px">
      <el-form :model="regForm" :rules="regRules" ref="regFormRef" label-width="80px">
        <el-form-item label="角色" prop="role">
          <el-radio-group v-model="regForm.role">
            <el-radio label="student">学生</el-radio>
            <el-radio label="teacher">教师</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="账号" prop="username">
          <el-input v-model="regForm.username" placeholder="3-20位字符" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="regForm.password" type="password" show-password placeholder="至少6位" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="regForm.realName" />
        </el-form-item>
        <el-form-item label="手机">
          <el-input v-model="regForm.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="regForm.email" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="registerVisible=false">取消</el-button>
        <el-button type="primary" @click="handleRegister" :loading="regLoading">注册</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { authApi } from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const registerVisible = ref(false)
const regFormRef = ref()
const regLoading = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const regForm = reactive({ role:'student', username:'', password:'', realName:'', phone:'', email:'' })
const regRules = {
  role: [{ required: true }],
  username: [{ required: true, min: 3, max: 20, message: '3-20位字符', trigger: 'blur' }],
  password: [{ required: true, min: 6, message: '至少6位', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}

function quickLogin(username) {
  form.username = username
  form.password = '123456'
}

async function handleLogin() {
  await formRef.value.validate()
  loading.value = true
  try {
    const data = await userStore.login(form)
    ElMessage.success(`欢迎，${data.realName}`)
    router.push(`/${data.role}/dashboard`)
  } catch (e) {
  } finally {
    loading.value = false
  }
}

async function handleRegister() {
  await regFormRef.value.validate()
  regLoading.value = true
  try {
    await authApi.register(regForm)
    ElMessage.success('注册成功，请登录')
    form.username = regForm.username
    form.password = regForm.password
    registerVisible.value = false
    Object.assign(regForm, { role:'student', username:'', password:'', realName:'', phone:'', email:'' })
  } catch (e) {
  } finally {
    regLoading.value = false
  }
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1a3a5c 0%, #2d6a9f 50%, #1a3a5c 100%);
}
.login-box {
  background: white;
  border-radius: 12px;
  padding: 40px;
  width: 420px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.3);
}
.login-header { text-align: center; margin-bottom: 30px; }
.login-header h1 { font-size: 20px; color: #1a3a5c; margin: 0 0 6px; }
.login-header p { color: #888; font-size: 13px; margin: 0; }
.login-hint { margin-top: 16px; }
.accounts { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 8px; }
.accounts span {
  font-size: 12px; color: #409eff; cursor: pointer;
  padding: 2px 8px; border: 1px solid #409eff; border-radius: 4px;
}
.accounts span:hover { background: #ecf5ff; }
</style>
