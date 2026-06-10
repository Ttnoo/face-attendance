<template>
  <div class="users">
    <el-card>
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <h3>用户管理</h3>
          <el-button type="primary" @click="openDialog()">
            <el-icon><Plus /></el-icon> 新增用户
          </el-button>
        </div>
      </template>

      <el-table :data="users" border stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="role" label="角色" width="80">
          <template #default="{ row }">
            <el-tag :type="row.role==='ADMIN'?'danger':'info'">{{ row.role }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status===1?'success':'danger'">{{ row.status===1?'启用':'禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        style="margin-top:16px;justify-content:flex-end"
        v-model:current-page="page"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="fetchUsers"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑用户' : '新增用户'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="用户名" required>
          <el-input v-model="form.username" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" :placeholder="isEdit ? '留空则不修改' : '请输入密码'" />
        </el-form-item>
        <el-form-item label="姓名" required>
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role">
            <el-option label="普通用户" value="USER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.statusBool" active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { getUsers, createUser, updateUser, deleteUser } from "@/api/user";

const users = ref([]);
const total = ref(0);
const page = ref(1);
const dialogVisible = ref(false);
const isEdit = ref(false);
const saving = ref(false);
const form = reactive({
  id: null, username: "", password: "", realName: "", email: "", phone: "",
  role: "USER", statusBool: true,
});

onMounted(() => fetchUsers());

async function fetchUsers() {
  try {
    const res = await getUsers({ page: page.value, size: 10 });
    users.value = res.data.records || [];
    total.value = res.data.total || 0;
  } catch (e) { /* ignore */ }
}

function openDialog(row) {
  if (row) {
    isEdit.value = true;
    Object.assign(form, {
      id: row.id, username: row.username, password: "", realName: row.realName,
      email: row.email || "", phone: row.phone || "", role: row.role,
      statusBool: row.status === 1,
    });
  } else {
    isEdit.value = false;
    Object.assign(form, {
      id: null, username: "", password: "", realName: "", email: "", phone: "",
      role: "USER", statusBool: true,
    });
  }
  dialogVisible.value = true;
}

async function handleSave() {
  if (!form.username || !form.realName) {
    ElMessage.warning("请填写必填项");
    return;
  }
  if (!isEdit.value && !form.password) {
    ElMessage.warning("请输入密码");
    return;
  }
  saving.value = true;
  try {
    const data = {
      id: form.id,
      username: form.username,
      password: form.password,
      realName: form.realName,
      email: form.email,
      phone: form.phone,
      role: form.role,
      status: form.statusBool ? 1 : 0,
    };
    if (isEdit.value) {
      await updateUser(data);
      ElMessage.success("更新成功");
    } else {
      await createUser(data);
      ElMessage.success("创建成功");
    }
    dialogVisible.value = false;
    fetchUsers();
  } catch (e) { /* ignore */ }
  finally { saving.value = false; }
}

async function handleDelete(id) {
  await ElMessageBox.confirm("确认删除该用户？", "警告", { type: "warning" });
  await deleteUser(id);
  ElMessage.success("删除成功");
  fetchUsers();
}
</script>
