<template>
  <div class="login-container">
    <div class="login-box">
      <h2>用户登录</h2>
      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label>用户名:</label>
          <input 
            type="text" 
            v-model="username" 
            placeholder="请输入用户名"
            required
          />
        </div>
        <div class="form-group">
          <label>密码:</label>
          <input 
            type="password" 
            v-model="password" 
            placeholder="请输入密码"
            required
          />
        </div>
        <button type="submit" class="btn-primary">登录</button>
        <div class="link">
          还没有账号？<router-link to="/register">去注册</router-link>
        </div>
      </form>
      <div v-if="errorMsg" class="error-msg">{{ errorMsg }}</div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'Login',
  data() {
    return {
      username: '',
      password: '',
      errorMsg: ''
    }
  },
  methods: {
    async handleLogin() {
      this.errorMsg = ''
      try {
        const response = await axios.post('/api/user/login', {
          username: this.username,
          password: this.password
        }, {
          withCredentials: true
        })
        
        if (response.data.code === 200) {
          this.$router.push('/home')
        } else {
          this.errorMsg = response.data.message
        }
      } catch (error) {
        this.errorMsg = '登录失败，请重试'
      }
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f0f2f5;
}

.login-box {
  background: white;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  width: 400px;
}

h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.form-group {
  margin-bottom: 20px;
}

label {
  display: block;
  margin-bottom: 8px;
  color: #555;
}

input {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

input:focus {
  outline: none;
  border-color: #1890ff;
}

.btn-primary {
  width: 100%;
  padding: 12px;
  background-color: #1890ff;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  cursor: pointer;
  margin-top: 10px;
}

.btn-primary:hover {
  background-color: #40a9ff;
}

.link {
  text-align: center;
  margin-top: 15px;
  color: #666;
}

.link a {
  color: #1890ff;
  text-decoration: none;
}

.link a:hover {
  text-decoration: underline;
}

.error-msg {
  color: #ff4d4f;
  text-align: center;
  margin-top: 15px;
}
</style>
