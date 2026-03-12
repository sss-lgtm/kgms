<template>
  <div class="resource-page">
    <div class="page-card panel query-panel">
      <el-form :inline="true" :model="filters" label-width="72px" size="small">
        <el-form-item label="关键词">
          <el-input v-model="filters.keyword" placeholder="教案/描述/文件名" clearable />
        </el-form-item>
        <el-form-item label="班级">
          <el-select v-model="filters.classIds" multiple clearable filterable placeholder="班级" style="width: 180px;">
            <el-option v-for="item in classOptions" :key="item.id" :label="item.className" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="主题">
          <el-select v-model="filters.themeIds" multiple clearable filterable placeholder="主题" style="width: 180px;">
            <el-option v-for="item in themeOptions" :key="item.id" :label="item.themeName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="文件类型">
          <el-select v-model="filters.fileTypes" multiple clearable placeholder="类型" style="width: 180px;">
            <el-option label="图片" value="IMAGE" />
            <el-option label="文档" value="DOCUMENT" />
            <el-option label="音频" value="AUDIO" />
            <el-option label="视频" value="VIDEO" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="活动日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            value-format="yyyy-MM-dd"
            range-separator="至"
            start-placeholder="开始"
            end-placeholder="结束"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="onSearch">检索</el-button>
          <el-button @click="resetQuery">重置</el-button>
          <el-button type="success" @click="openUpload">上传资源</el-button>
          <el-button type="warning" plain @click="openFavorites">我的收藏</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :md="17">
        <div class="page-card panel table-panel">
          <el-table :data="records" border stripe v-loading="loading" style="width: 100%;">
            <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
            <el-table-column prop="uploaderName" label="上传者" width="100" />
            <el-table-column prop="fileType" label="类型" width="95" />
            <el-table-column prop="visibility" label="可见性" width="95" />
            <el-table-column prop="activityDate" label="活动日期" width="110" />
            <el-table-column prop="createdAt" label="上传时间" width="160" />
            <el-table-column label="操作" width="300" fixed="right">
              <template slot-scope="scope">
                <el-button size="mini" type="primary" plain @click="download(scope.row)">下载</el-button>
                <el-button size="mini" type="warning" plain @click="toggleFav(scope.row)">
                  {{ scope.row.favorite ? '取消收藏' : '收藏' }}
                </el-button>
                <el-button size="mini" plain @click="openEdit(scope.row)">编辑</el-button>
                <el-button v-if="canDelete(scope.row)" size="mini" type="danger" plain @click="remove(scope.row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pager">
            <el-pagination
              layout="total, prev, pager, next, sizes"
              :total="total"
              :page-size="filters.pageSize"
              :current-page="filters.pageNo"
              :page-sizes="[10, 20, 30, 50]"
              @current-change="changePage"
              @size-change="changePageSize"
            />
          </div>
        </div>
      </el-col>

      <el-col :xs="24" :md="7">
        <div class="page-card panel side-panel">
          <h3>热门标签</h3>
          <div class="tags">
            <el-tag
              v-for="tag in hotTags"
              :key="tag.tagId"
              class="tag"
              effect="plain"
              @click.native="useTag(tag.tagName)"
            >
              {{ tag.tagName }} ({{ tag.useCount }})
            </el-tag>
          </div>
          <el-divider />
          <h3>最近上传</h3>
          <ul class="recent-list">
            <li v-for="item in recentList" :key="item.id" @click="openEdit(item)">
              <span>{{ item.title }}</span>
              <small>{{ item.createdAt }}</small>
            </li>
          </ul>
        </div>
      </el-col>
    </el-row>

    <el-dialog :visible.sync="uploadVisible" width="760px" title="上传资源" :close-on-click-modal="false">
      <el-alert
        type="info"
        :closable="false"
        title="文件名规则：{班级名}_{活动主题}_{创建日期}，示例：彩虹班_安全教育_2026-03-12.jpg"
        style="margin-bottom: 12px;"
      />
      <el-form :model="uploadForm" label-width="90px">
        <el-form-item label="标题(单文件)">
          <el-input v-model="uploadForm.title" placeholder="多文件上传时自动使用原文件名" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="uploadForm.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="可见性">
          <el-radio-group v-model="uploadForm.visibility">
            <el-radio label="PUBLIC">公开</el-radio>
            <el-radio label="CLASS_ONLY">本班</el-radio>
            <el-radio label="PRIVATE">个人</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="活动日期">
          <el-date-picker v-model="uploadForm.activityDate" value-format="yyyy-MM-dd" type="date" />
        </el-form-item>
        <el-form-item label="班级">
          <el-select
            v-model="uploadForm.classIds"
            multiple
            clearable
            style="width: 100%;"
            :disabled="!isPrincipal && uploadForm.visibility === 'CLASS_ONLY'"
          >
            <el-option v-for="item in classOptions" :key="item.id" :label="item.className" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="主题">
          <el-select v-model="uploadForm.themeIds" multiple clearable style="width: 100%;">
            <el-option v-for="item in themeOptions" :key="item.id" :label="item.themeName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="uploadForm.tagIds" multiple clearable style="width: 100%;">
            <el-option v-for="item in tagOptions" :key="item.id" :label="item.tagName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="文件">
          <el-upload
            drag
            multiple
            action="#"
            :auto-upload="false"
            :file-list="uploadFiles"
            :on-change="onFileChange"
            :on-remove="onFileRemove"
          >
            <i class="el-icon-upload" />
            <div class="el-upload__text">将文件拖到此处，或<em>点击选择</em></div>
          </el-upload>
          <el-progress v-if="uploadProgress > 0" :percentage="uploadProgress" style="margin-top: 10px;" />
        </el-form-item>
      </el-form>
      <div v-if="uploadResult" class="upload-result">
        <el-alert
          :type="uploadResult.failCount > 0 ? 'warning' : 'success'"
          :closable="false"
          :title="`上传结果：共 ${uploadResult.totalCount} 个，成功 ${uploadResult.successCount} 个，失败 ${uploadResult.failCount} 个`"
        />
        <el-table
          v-if="uploadResult.failedList && uploadResult.failedList.length"
          :data="uploadResult.failedList"
          size="mini"
          border
          stripe
          style="margin-top: 10px;"
        >
          <el-table-column prop="originalFilename" label="失败文件" min-width="220" show-overflow-tooltip />
          <el-table-column prop="reason" label="失败原因" min-width="300" show-overflow-tooltip />
        </el-table>
      </div>
      <span slot="footer">
        <el-button @click="uploadVisible = false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="submitUpload">开始上传</el-button>
      </span>
    </el-dialog>

    <el-dialog :visible.sync="editVisible" width="640px" title="编辑资源" :close-on-click-modal="false">
      <el-form :model="editForm" label-width="90px">
        <el-form-item label="标题">
          <el-input v-model="editForm.title" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="editForm.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="可见性">
          <el-radio-group v-model="editForm.visibility">
            <el-radio label="PUBLIC">公开</el-radio>
            <el-radio label="CLASS_ONLY">本班</el-radio>
            <el-radio label="PRIVATE">个人</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="活动日期">
          <el-date-picker v-model="editForm.activityDate" value-format="yyyy-MM-dd" type="date" />
        </el-form-item>
        <el-form-item label="班级">
          <el-select
            v-model="editForm.classIds"
            multiple
            clearable
            style="width: 100%;"
            :disabled="!isPrincipal && editForm.visibility === 'CLASS_ONLY'"
          >
            <el-option v-for="item in classOptions" :key="item.id" :label="item.className" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="主题">
          <el-select v-model="editForm.themeIds" multiple clearable style="width: 100%;">
            <el-option v-for="item in themeOptions" :key="item.id" :label="item.themeName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="editForm.tagIds" multiple clearable style="width: 100%;">
            <el-option v-for="item in tagOptions" :key="item.id" :label="item.tagName" :value="item.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">保存</el-button>
      </span>
    </el-dialog>

    <el-drawer title="我的收藏" :visible.sync="favoriteVisible" size="50%">
      <div style="padding: 0 16px;">
        <el-table :data="favoriteRecords" border stripe>
          <el-table-column prop="title" label="标题" min-width="180" />
          <el-table-column prop="uploaderName" label="上传者" width="100" />
          <el-table-column prop="fileType" label="类型" width="100" />
          <el-table-column label="操作" width="120">
            <template slot-scope="scope">
              <el-button type="text" @click="download(scope.row)">下载</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="pager">
          <el-pagination
            layout="total, prev, pager, next"
            :total="favoriteTotal"
            :page-size="favoritePageSize"
            :current-page="favoritePageNo"
            @current-change="changeFavoritePage"
          />
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script>
import axios from 'axios';
import {
  deleteResource,
  getHotTags,
  getMyFavorites,
  getRecent,
  listClasses,
  listTags,
  listThemes,
  searchResources,
  toggleFavorite,
  updateResource,
  uploadResources
} from '@/api/resource';

export default {
  name: 'ResourceCenter',
  data() {
    return {
      loading: false,
      filters: {
        keyword: '',
        classIds: [],
        themeIds: [],
        fileTypes: [],
        pageNo: 1,
        pageSize: 10,
        sortBy: 'created_at',
        sortOrder: 'desc'
      },
      dateRange: [],
      total: 0,
      records: [],
      classOptions: [],
      themeOptions: [],
      tagOptions: [],
      hotTags: [],
      recentList: [],
      uploadVisible: false,
      uploading: false,
      uploadProgress: 0,
      uploadFiles: [],
      uploadResult: null,
      uploadForm: {
        title: '',
        description: '',
        visibility: 'PRIVATE',
        activityDate: '',
        classIds: [],
        themeIds: [],
        tagIds: []
      },
      editVisible: false,
      editForm: {
        id: null,
        title: '',
        description: '',
        visibility: 'PRIVATE',
        activityDate: '',
        classIds: [],
        themeIds: [],
        tagIds: []
      },
      favoriteVisible: false,
      favoriteRecords: [],
      favoriteTotal: 0,
      favoritePageNo: 1,
      favoritePageSize: 10
    };
  },
  computed: {
    currentUser() {
      return this.$store.state.user || {};
    },
    ownClassId() {
      return this.currentUser.classId || null;
    },
    isPrincipal() {
      return this.$store.getters.isPrincipal;
    }
  },
  watch: {
    'uploadForm.visibility'(value) {
      if (value === 'CLASS_ONLY') {
        this.enforceClassOnlyBinding('upload');
      }
    },
    'editForm.visibility'(value) {
      if (value === 'CLASS_ONLY') {
        this.enforceClassOnlyBinding('edit');
      }
    }
  },
  created() {
    this.bootstrap();
  },
  methods: {
    async bootstrap() {
      await Promise.all([this.loadOptions(), this.loadSideData(), this.loadRecords()]);
    },
    async loadOptions() {
      const [classes, themes, tags] = await Promise.all([listClasses(), listThemes(), listTags()]);
      this.classOptions = classes || [];
      this.themeOptions = themes || [];
      this.tagOptions = tags || [];
    },
    async loadSideData() {
      const [hotTags, recent] = await Promise.all([getHotTags(10), getRecent(8)]);
      this.hotTags = hotTags || [];
      this.recentList = recent || [];
    },
    buildQuery() {
      const payload = {
        keyword: this.filters.keyword,
        classIds: this.filters.classIds,
        themeIds: this.filters.themeIds,
        fileTypes: this.filters.fileTypes,
        pageNo: this.filters.pageNo,
        pageSize: this.filters.pageSize,
        sortBy: this.filters.sortBy,
        sortOrder: this.filters.sortOrder
      };
      if (this.dateRange && this.dateRange.length === 2) {
        payload.startDate = this.dateRange[0];
        payload.endDate = this.dateRange[1];
      }
      return payload;
    },
    async loadRecords() {
      this.loading = true;
      try {
        const data = await searchResources(this.buildQuery());
        this.records = data.records || [];
        this.total = data.total || 0;
      } finally {
        this.loading = false;
      }
    },
    onSearch() {
      this.filters.pageNo = 1;
      this.loadRecords();
    },
    resetQuery() {
      this.filters.keyword = '';
      this.filters.classIds = [];
      this.filters.themeIds = [];
      this.filters.fileTypes = [];
      this.dateRange = [];
      this.filters.pageNo = 1;
      this.loadRecords();
    },
    changePage(pageNo) {
      this.filters.pageNo = pageNo;
      this.loadRecords();
    },
    changePageSize(pageSize) {
      this.filters.pageSize = pageSize;
      this.filters.pageNo = 1;
      this.loadRecords();
    },
    useTag(tagName) {
      this.filters.keyword = tagName;
      this.onSearch();
    },
    openUpload() {
      this.uploadVisible = true;
      this.uploadProgress = 0;
      this.uploadFiles = [];
      this.uploadResult = null;
      this.uploadForm = {
        title: '',
        description: '',
        visibility: 'PRIVATE',
        activityDate: '',
        classIds: [],
        themeIds: [],
        tagIds: []
      };
      this.enforceClassOnlyBinding('upload');
    },
    onFileChange(file, fileList) {
      this.uploadFiles = fileList;
    },
    onFileRemove(file, fileList) {
      this.uploadFiles = fileList;
    },
    async submitUpload() {
      if (!this.uploadFiles.length) {
        this.$message.warning('请先选择文件');
        return;
      }
      this.enforceClassOnlyBinding('upload');
      const formData = new FormData();
      this.uploadFiles.forEach(item => {
        formData.append('files', item.raw);
      });
      formData.append('title', this.uploadForm.title || '');
      formData.append('description', this.uploadForm.description || '');
      formData.append('visibility', this.uploadForm.visibility || 'PRIVATE');
      formData.append('activityDate', this.uploadForm.activityDate || '');
      formData.append('classIds', this.uploadForm.classIds.join(','));
      formData.append('themeIds', this.uploadForm.themeIds.join(','));
      formData.append('tagIds', this.uploadForm.tagIds.join(','));

      this.uploading = true;
      try {
        const result = await uploadResources(formData, evt => {
          if (!evt.total) return;
          this.uploadProgress = Math.round((evt.loaded / evt.total) * 100);
        });
        this.uploadResult = result || null;
        const successCount = (result && result.successCount) || 0;
        const failCount = (result && result.failCount) || 0;
        if (failCount === 0) {
          this.$message.success(`上传成功，共 ${successCount} 个文件`);
          this.uploadVisible = false;
          this.uploadFiles = [];
        } else if (successCount > 0) {
          this.$message.warning(`上传完成：成功 ${successCount} 个，失败 ${failCount} 个`);
        } else {
          this.$message.error(`上传失败，共 ${failCount} 个文件`);
        }
        await Promise.all([this.loadRecords(), this.loadSideData()]);
      } finally {
        this.uploading = false;
      }
    },
    openEdit(row) {
      this.editForm = {
        id: row.id,
        title: row.title,
        description: row.description || '',
        visibility: row.visibility,
        activityDate: row.activityDate || '',
        classIds: (row.classes || []).map(c => c.id),
        themeIds: (row.themes || []).map(t => t.id),
        tagIds: (row.tags || []).map(t => t.id)
      };
      this.enforceClassOnlyBinding('edit');
      this.editVisible = true;
    },
    async submitEdit() {
      this.enforceClassOnlyBinding('edit');
      await updateResource(this.editForm.id, {
        title: this.editForm.title,
        description: this.editForm.description,
        visibility: this.editForm.visibility,
        activityDate: this.editForm.activityDate,
        classIds: this.editForm.classIds,
        themeIds: this.editForm.themeIds,
        tagIds: this.editForm.tagIds
      });
      this.$message.success('保存成功');
      this.editVisible = false;
      await Promise.all([this.loadRecords(), this.loadSideData()]);
    },
    async remove(row) {
      await this.$confirm('确认删除该资源吗？', '提示', { type: 'warning' });
      await deleteResource(row.id);
      this.$message.success('删除成功');
      await Promise.all([this.loadRecords(), this.loadSideData()]);
    },
    canDelete(row) {
      return this.isPrincipal || row.uploaderId === this.currentUser.id;
    },
    async toggleFav(row) {
      await toggleFavorite(row.id, !row.favorite);
      row.favorite = !row.favorite;
      this.$message.success(row.favorite ? '已收藏' : '已取消收藏');
    },
    async download(row) {
      const token = localStorage.getItem('kgms_token');
      const response = await axios.get(`/api/resources/${row.id}/download`, {
        responseType: 'blob',
        headers: { Authorization: `Bearer ${token}` }
      });
      const blob = new Blob([response.data]);
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = row.originalFilename || row.title;
      a.click();
      window.URL.revokeObjectURL(url);
    },
    async openFavorites() {
      this.favoriteVisible = true;
      this.favoritePageNo = 1;
      await this.loadFavorites();
    },
    async loadFavorites() {
      const data = await getMyFavorites(this.favoritePageNo, this.favoritePageSize);
      this.favoriteRecords = data.records || [];
      this.favoriteTotal = data.total || 0;
    },
    async changeFavoritePage(pageNo) {
      this.favoritePageNo = pageNo;
      await this.loadFavorites();
    },
    enforceClassOnlyBinding(mode) {
      if (this.isPrincipal) {
        return;
      }
      if (!this.ownClassId) {
        return;
      }
      if (mode === 'upload' && this.uploadForm.visibility === 'CLASS_ONLY') {
        this.uploadForm.classIds = [this.ownClassId];
      }
      if (mode === 'edit' && this.editForm.visibility === 'CLASS_ONLY') {
        this.editForm.classIds = [this.ownClassId];
      }
    }
  }
};
</script>

<style scoped>
.resource-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.panel {
  padding: 14px;
}

.query-panel {
  padding-bottom: 6px;
}

.table-panel {
  min-height: 560px;
}

.side-panel h3 {
  margin: 8px 0 12px;
  color: #2a455f;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag {
  cursor: pointer;
}

.recent-list {
  list-style: none;
  margin: 0;
  padding: 0;
}

.recent-list li {
  padding: 10px 0;
  border-bottom: 1px dashed #e4edf5;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.recent-list li small {
  color: #7991a6;
}

.pager {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
}

.upload-result {
  margin-top: 6px;
}
</style>
