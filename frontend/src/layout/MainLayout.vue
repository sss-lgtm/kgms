<template>
  <div class="layout-shell">
    <aside class="sidebar page-card">
      <div class="brand">幼儿园资源系统</div>
      <el-menu :default-active="activeMenu" @select="go" class="menu" background-color="transparent" text-color="#264059" active-text-color="#1f7ae0">
        <el-menu-item index="/dashboard">总览</el-menu-item>
        <el-menu-item index="/resources">资源中心</el-menu-item>
        <el-menu-item v-if="isPrincipal" index="/users">用户管理</el-menu-item>
        <el-menu-item v-if="isPrincipal" index="/dictionary">基础数据</el-menu-item>
      </el-menu>
    </aside>

    <main class="main-area">
      <header class="topbar page-card">
        <div class="title">{{ pageTitle }}</div>
        <div class="actions">
          <span class="user-tag">{{ userName }}（{{ roleText }}）</span>
          <el-button size="mini" type="danger" plain @click="handleLogout">退出</el-button>
        </div>
      </header>

      <section class="content">
        <transition name="fade" mode="out-in">
          <router-view />
        </transition>
      </section>
    </main>
  </div>
</template>

<script>
export default {
  name: 'MainLayout',
  computed: {
    activeMenu() {
      return this.$route.path;
    },
    pageTitle() {
      return {
        '/dashboard': '系统总览',
        '/resources': '资源中心',
        '/users': '用户管理',
        '/dictionary': '基础数据管理'
      }[this.$route.path] || '幼儿园资源管理与检索系统';
    },
    userName() {
      return (this.$store.state.user && this.$store.state.user.realName) || '-';
    },
    roleText() {
      const roles = this.$store.getters.roles;
      if (roles.includes('PRINCIPAL')) return '园长';
      if (roles.includes('TEACHER')) return '教师';
      if (roles.includes('NURSE')) return '保育员';
      return '访客';
    },
    isPrincipal() {
      return this.$store.getters.isPrincipal;
    }
  },
  methods: {
    go(index) {
      if (index !== this.$route.path) {
        this.$router.push(index);
      }
    },
    async handleLogout() {
      await this.$store.dispatch('doLogout');
      this.$router.replace('/login');
    }
  }
};
</script>

<style scoped>
.layout-shell {
  display: flex;
  min-height: 100vh;
  padding: 18px;
  gap: 16px;
}

.sidebar {
  width: 220px;
  padding: 20px 10px;
}

.brand {
  font-size: 20px;
  font-weight: 700;
  color: #1f7ae0;
  letter-spacing: 1px;
  text-align: center;
  margin-bottom: 14px;
}

.menu {
  border-right: none;
}

.main-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 18px;
}

.title {
  font-size: 18px;
  font-weight: 700;
}

.actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-tag {
  font-size: 13px;
  color: #47617a;
}

.content {
  flex: 1;
}

@media (max-width: 900px) {
  .layout-shell {
    flex-direction: column;
  }

  .sidebar {
    width: 100%;
  }
}
</style>
