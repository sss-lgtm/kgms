<template>
  <div class="dashboard">
    <el-row :gutter="16" class="mb">
      <el-col :xs="24" :sm="8">
        <div class="card stat page-card">
          <div class="label">最近上传</div>
          <div class="value">{{ recent.length }}</div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="8">
        <div class="card stat page-card">
          <div class="label">热门标签</div>
          <div class="value">{{ hotTags.length }}</div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="8">
        <div class="card stat page-card">
          <div class="label">我的收藏</div>
          <div class="value">{{ favoriteTotal }}</div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :xs="24" :md="14">
        <div class="page-card panel">
          <div class="panel-title">最近上传</div>
          <el-timeline>
            <el-timeline-item
              v-for="item in recent"
              :key="item.id"
              :timestamp="item.createdAt"
              placement="top"
            >
              <div class="line-title">{{ item.title }}</div>
              <div class="line-meta">{{ item.uploaderName }} · {{ item.fileType }} · {{ item.visibility }}</div>
            </el-timeline-item>
          </el-timeline>
        </div>
      </el-col>

      <el-col :xs="24" :md="10">
        <div class="page-card panel">
          <div class="panel-title">热门标签</div>
          <div class="tags">
            <el-tag v-for="tag in hotTags" :key="tag.tagId" class="tag" type="success" effect="plain">
              {{ tag.tagName }} ({{ tag.useCount }})
            </el-tag>
          </div>
          <el-divider />
          <div class="panel-title">当前登录用户</div>
          <div class="profile">
            <p>姓名：{{ user.realName }}</p>
            <p>用户名：{{ user.username }}</p>
            <p>角色：{{ user.roles && user.roles.join(' / ') }}</p>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getHotTags, getMyFavorites, getRecent } from '@/api/resource';

export default {
  name: 'DashboardView',
  data() {
    return {
      recent: [],
      hotTags: [],
      favoriteTotal: 0
    };
  },
  computed: {
    user() {
      return this.$store.state.user || {};
    }
  },
  created() {
    this.loadData();
  },
  methods: {
    async loadData() {
      const [recent, hotTags, favorites] = await Promise.all([
        getRecent(6),
        getHotTags(10),
        getMyFavorites(1, 1)
      ]);
      this.recent = recent || [];
      this.hotTags = hotTags || [];
      this.favoriteTotal = favorites ? favorites.total : 0;
    }
  }
};
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.mb {
  margin-bottom: 4px;
}

.card.stat {
  padding: 18px;
}

.label {
  font-size: 14px;
  color: #62809c;
}

.value {
  margin-top: 8px;
  font-size: 34px;
  font-weight: 700;
  color: #1f7ae0;
}

.panel {
  padding: 18px;
  min-height: 380px;
}

.panel-title {
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 12px;
}

.line-title {
  font-weight: 600;
}

.line-meta {
  color: #6f859a;
  margin-top: 4px;
  font-size: 12px;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.tag {
  margin: 0;
}

.profile p {
  margin: 8px 0;
}
</style>
