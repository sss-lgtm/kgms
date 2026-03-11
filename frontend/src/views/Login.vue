<template>
  <div class="login-page">
    <div class="login-card page-card">
      <div class="left">
        <h1>幼儿园资源管理与检索系统</h1>
        <p>支持图片、教案、音视频的全生命周期管理与多维检索。</p>
        <ul>
          <li>多文件上传与智能元数据提取</li>
          <li>主题/班级/标签联合筛选</li>
          <li>热门标签、最近上传、我的收藏</li>
        </ul>
      </div>

      <div class="right">
        <h2>账号登录</h2>
        <el-form ref="form" :model="form" :rules="rules" label-width="70px" @keyup.enter.native="submit">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" style="width: 100%;" @click="submit">登录</el-button>
          </el-form-item>
        </el-form>
        <div class="tip">默认演示账号：`principal / teacher_a / nurse_a`，密码均为 `123456`</div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'LoginView',
  data() {
    return {
      loading: false,
      form: {
        username: 'principal',
        password: '123456'
      },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      }
    };
  },
  methods: {
    submit() {
      this.$refs.form.validate(async valid => {
        if (!valid) return;
        this.loading = true;
        try {
          await this.$store.dispatch('doLogin', this.form);
          this.$router.replace('/dashboard');
        } finally {
          this.loading = false;
        }
      });
    }
  }
};
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}

.login-card {
  width: 980px;
  max-width: 100%;
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  overflow: hidden;
}

.left {
  background: linear-gradient(160deg, rgba(31, 122, 224, 0.92), rgba(47, 165, 106, 0.86));
  color: #fff;
  padding: 42px 38px;
}

.left h1 {
  margin: 0 0 16px;
  font-size: 32px;
  line-height: 1.3;
}

.left p {
  margin: 0 0 18px;
  opacity: 0.95;
}

.left ul {
  margin: 0;
  padding-left: 20px;
  line-height: 1.9;
}

.right {
  padding: 36px 34px;
}

.right h2 {
  margin: 0 0 16px;
  color: #22384f;
}

.tip {
  margin-top: 8px;
  color: #6a7f95;
  font-size: 12px;
  line-height: 1.5;
}

@media (max-width: 900px) {
  .login-card {
    grid-template-columns: 1fr;
  }

  .left {
    padding: 28px 24px;
  }

  .right {
    padding: 24px;
  }
}
</style>
