<template>
  <div>
    <div v-if="!isPrincipal" class="page-card no-auth">仅园长可访问用户管理模块。</div>
    <div v-else class="user-page">
      <div class="page-card panel">
        <el-form :inline="true" size="small">
          <el-form-item>
            <el-input v-model="keyword" placeholder="用户名/姓名" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="loadUsers">查询</el-button>
            <el-button type="success" @click="openCreate">新增用户</el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="page-card panel">
        <el-table :data="users" border stripe v-loading="loading">
          <el-table-column prop="username" label="用户名" width="130" />
          <el-table-column prop="realName" label="姓名" width="120" />
          <el-table-column prop="className" label="所属班级" width="120" />
          <el-table-column prop="roles" label="角色">
            <template slot-scope="scope">
              <el-tag v-for="role in scope.row.roles" :key="role" style="margin-right: 6px;" size="mini">{{ role }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="enabled" label="状态" width="90">
            <template slot-scope="scope">
              <el-tag :type="scope.row.enabled === 1 ? 'success' : 'info'" size="mini">
                {{ scope.row.enabled === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" width="160" />
          <el-table-column label="操作" width="120">
            <template slot-scope="scope">
              <el-button type="text" @click="openEdit(scope.row)">编辑</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <el-dialog :visible.sync="dialogVisible" :title="dialogMode === 'create' ? '新增用户' : '编辑用户'" width="560px">
        <el-form ref="form" :model="form" :rules="rules" label-width="90px">
          <el-form-item label="用户名" prop="username" v-if="dialogMode === 'create'">
            <el-input v-model="form.username" />
          </el-form-item>
          <el-form-item label="密码" prop="password" v-if="dialogMode === 'create'">
            <el-input v-model="form.password" type="password" show-password />
          </el-form-item>
          <el-form-item label="姓名" prop="realName">
            <el-input v-model="form.realName" />
          </el-form-item>
          <el-form-item label="班级">
            <el-select v-model="form.classId" clearable style="width: 100%;">
              <el-option v-for="c in classOptions" :key="c.id" :label="c.className" :value="c.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="角色" prop="roles">
            <el-checkbox-group v-model="form.roles">
              <el-checkbox v-for="r in roleOptions" :key="r.roleCode" :label="r.roleCode">{{ r.roleName }}</el-checkbox>
            </el-checkbox-group>
          </el-form-item>
          <el-form-item label="状态">
            <el-radio-group v-model="form.enabled">
              <el-radio :label="1">启用</el-radio>
              <el-radio :label="0">禁用</el-radio>
            </el-radio-group>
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
import { createUser, listRoles, listUsers, updateUser } from '@/api/admin';
import { listClasses } from '@/api/resource';

export default {
  name: 'UserManage',
  data() {
    return {
      loading: false,
      keyword: '',
      users: [],
      roleOptions: [],
      classOptions: [],
      dialogVisible: false,
      dialogMode: 'create',
      form: {
        id: null,
        username: '',
        password: '',
        realName: '',
        classId: null,
        roles: [],
        enabled: 1
      },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
        realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        roles: [{ required: true, type: 'array', message: '请选择角色', trigger: 'change' }]
      }
    };
  },
  computed: {
    isPrincipal() {
      return this.$store.getters.isPrincipal;
    }
  },
  created() {
    if (this.isPrincipal) {
      this.bootstrap();
    }
  },
  methods: {
    async bootstrap() {
      const [roles, classes] = await Promise.all([listRoles(), listClasses()]);
      this.roleOptions = roles || [];
      this.classOptions = classes || [];
      await this.loadUsers();
    },
    async loadUsers() {
      this.loading = true;
      try {
        this.users = await listUsers(this.keyword);
      } finally {
        this.loading = false;
      }
    },
    openCreate() {
      this.dialogMode = 'create';
      this.dialogVisible = true;
      this.form = {
        id: null,
        username: '',
        password: '',
        realName: '',
        classId: null,
        roles: [],
        enabled: 1
      };
    },
    openEdit(row) {
      this.dialogMode = 'edit';
      this.dialogVisible = true;
      this.form = {
        id: row.id,
        username: row.username,
        password: '',
        realName: row.realName,
        classId: row.classId,
        roles: row.roles || [],
        enabled: row.enabled
      };
    },
    submit() {
      this.$refs.form.validate(async valid => {
        if (!valid) return;
        if (this.dialogMode === 'create') {
          await createUser(this.form);
        } else {
          await updateUser(this.form.id, {
            realName: this.form.realName,
            classId: this.form.classId,
            roles: this.form.roles,
            enabled: this.form.enabled
          });
        }
        this.$message.success('保存成功');
        this.dialogVisible = false;
        await this.loadUsers();
      });
    }
  }
};
</script>

<style scoped>
.user-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.panel {
  padding: 14px;
}

.no-auth {
  padding: 30px;
  text-align: center;
  color: #607a94;
}
</style>
