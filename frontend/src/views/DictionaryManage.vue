<template>
  <div>
    <div v-if="!isPrincipal" class="page-card no-auth">仅园长可访问基础数据管理模块。</div>
    <div v-else class="dict-page">
      <el-row :gutter="16">
        <el-col :xs="24" :md="8">
          <div class="page-card panel">
            <div class="head">
              <h3>班级管理</h3>
              <el-button type="primary" size="mini" @click="openDialog('class')">新增</el-button>
            </div>
            <el-table :data="classes" border stripe size="mini">
              <el-table-column prop="className" label="班级" />
              <el-table-column prop="grade" label="年级" width="80" />
              <el-table-column label="操作" width="130">
                <template slot-scope="scope">
                  <el-button type="text" @click="openDialog('class', scope.row)">编辑</el-button>
                  <el-button type="text" style="color:#e55" @click="removeItem('class', scope.row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-col>

        <el-col :xs="24" :md="8">
          <div class="page-card panel">
            <div class="head">
              <h3>主题管理</h3>
              <el-button type="primary" size="mini" @click="openDialog('theme')">新增</el-button>
            </div>
            <el-table :data="themes" border stripe size="mini">
              <el-table-column prop="themeName" label="主题" />
              <el-table-column label="操作" width="130">
                <template slot-scope="scope">
                  <el-button type="text" @click="openDialog('theme', scope.row)">编辑</el-button>
                  <el-button type="text" style="color:#e55" @click="removeItem('theme', scope.row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-col>

        <el-col :xs="24" :md="8">
          <div class="page-card panel">
            <div class="head">
              <h3>标签管理</h3>
              <el-button type="primary" size="mini" @click="openDialog('tag')">新增</el-button>
            </div>
            <el-table :data="tags" border stripe size="mini">
              <el-table-column prop="tagName" label="标签" />
              <el-table-column label="操作" width="130">
                <template slot-scope="scope">
                  <el-button type="text" @click="openDialog('tag', scope.row)">编辑</el-button>
                  <el-button type="text" style="color:#e55" @click="removeItem('tag', scope.row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-col>
      </el-row>

      <el-dialog :visible.sync="dialogVisible" :title="dialogTitle" width="420px">
        <el-form ref="form" :model="form" :rules="rules" label-width="90px">
          <el-form-item v-if="dialogType === 'class'" label="班级名称" prop="className">
            <el-input v-model="form.className" />
          </el-form-item>
          <el-form-item v-if="dialogType === 'class'" label="年级">
            <el-input v-model="form.grade" />
          </el-form-item>
          <el-form-item v-if="dialogType === 'class'" label="描述">
            <el-input v-model="form.description" type="textarea" :rows="2" />
          </el-form-item>

          <el-form-item v-if="dialogType === 'theme'" label="主题名称" prop="themeName">
            <el-input v-model="form.themeName" />
          </el-form-item>
          <el-form-item v-if="dialogType === 'theme'" label="描述">
            <el-input v-model="form.description" type="textarea" :rows="2" />
          </el-form-item>

          <el-form-item v-if="dialogType === 'tag'" label="标签名称" prop="tagName">
            <el-input v-model="form.tagName" />
          </el-form-item>
        </el-form>
        <span slot="footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submit">保存</el-button>
        </span>
      </el-dialog>
    </div>
  </div>
</template>

<script>
import {
  createClass,
  createTag,
  createTheme,
  deleteClass,
  deleteTag,
  deleteTheme,
  updateClass,
  updateTag,
  updateTheme
} from '@/api/admin';
import { listClasses, listTags, listThemes } from '@/api/resource';

export default {
  name: 'DictionaryManage',
  data() {
    return {
      classes: [],
      themes: [],
      tags: [],
      dialogVisible: false,
      dialogType: 'class',
      dialogMode: 'create',
      form: {
        id: null,
        className: '',
        grade: '',
        description: '',
        themeName: '',
        tagName: ''
      },
      rules: {
        className: [{ required: true, message: '请输入班级名称', trigger: 'blur' }],
        themeName: [{ required: true, message: '请输入主题名称', trigger: 'blur' }],
        tagName: [{ required: true, message: '请输入标签名称', trigger: 'blur' }]
      }
    };
  },
  computed: {
    isPrincipal() {
      return this.$store.getters.isPrincipal;
    },
    dialogTitle() {
      const map = { class: '班级', theme: '主题', tag: '标签' };
      return `${this.dialogMode === 'create' ? '新增' : '编辑'}${map[this.dialogType]}`;
    }
  },
  created() {
    if (this.isPrincipal) {
      this.loadData();
    }
  },
  methods: {
    async loadData() {
      const [classes, themes, tags] = await Promise.all([listClasses(), listThemes(), listTags()]);
      this.classes = classes || [];
      this.themes = themes || [];
      this.tags = tags || [];
    },
    openDialog(type, row) {
      this.dialogType = type;
      this.dialogMode = row ? 'edit' : 'create';
      this.dialogVisible = true;
      this.form = row
        ? { ...row }
        : {
            id: null,
            className: '',
            grade: '',
            description: '',
            themeName: '',
            tagName: ''
          };
    },
    async removeItem(type, row) {
      await this.$confirm('确认删除吗？', '提示', { type: 'warning' });
      if (type === 'class') await deleteClass(row.id);
      if (type === 'theme') await deleteTheme(row.id);
      if (type === 'tag') await deleteTag(row.id);
      this.$message.success('删除成功');
      await this.loadData();
    },
    submit() {
      this.$refs.form.validate(async valid => {
        if (!valid) return;
        if (this.dialogType === 'class') {
          if (this.dialogMode === 'create') await createClass(this.form);
          else await updateClass(this.form.id, this.form);
        }
        if (this.dialogType === 'theme') {
          if (this.dialogMode === 'create') await createTheme(this.form);
          else await updateTheme(this.form.id, this.form);
        }
        if (this.dialogType === 'tag') {
          if (this.dialogMode === 'create') await createTag(this.form);
          else await updateTag(this.form.id, this.form);
        }
        this.$message.success('保存成功');
        this.dialogVisible = false;
        await this.loadData();
      });
    }
  }
};
</script>

<style scoped>
.dict-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.panel {
  padding: 12px;
  min-height: 420px;
}

.head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.head h3 {
  margin: 0;
  font-size: 16px;
  color: #2a445d;
}

.no-auth {
  padding: 30px;
  text-align: center;
  color: #607a94;
}
</style>
