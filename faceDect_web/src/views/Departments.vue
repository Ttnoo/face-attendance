<template>
  <div class="departments">
    <el-card>
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <h3>部门管理</h3>
          <el-button type="primary" @click="openDialog()">
            <el-icon><Plus /></el-icon> 新增部门
          </el-button>
        </div>
      </template>

      <el-table :data="departments" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="部门名称" width="200" />
        <el-table-column prop="parentId" label="父级ID" width="100">
          <template #default="{ row }">{{ row.parentId === 0 ? '-' : row.parentId }}</template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑部门' : '新增部门'" width="450px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="部门名称" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="父级部门">
          <el-select v-model="form.parentId" clearable placeholder="无（顶级部门）" style="width:100%">
            <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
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
import { getDepartments, createDepartment, updateDepartment, deleteDepartment } from "@/api/department";

const departments = ref([]);
const dialogVisible = ref(false);
const isEdit = ref(false);
const saving = ref(false);
const form = reactive({ id: null, name: "", parentId: 0, sortOrder: 0 });

onMounted(() => fetchDepartments());

async function fetchDepartments() {
  try {
    const res = await getDepartments();
    departments.value = res.data || [];
  } catch (e) { /* ignore */ }
}

function openDialog(row) {
  if (row) {
    isEdit.value = true;
    Object.assign(form, { id: row.id, name: row.name, parentId: row.parentId || 0, sortOrder: row.sortOrder || 0 });
  } else {
    isEdit.value = false;
    Object.assign(form, { id: null, name: "", parentId: 0, sortOrder: 0 });
  }
  dialogVisible.value = true;
}

async function handleSave() {
  if (!form.name) { ElMessage.warning("请输入部门名称"); return; }
  saving.value = true;
  try {
    if (isEdit.value) {
      await updateDepartment({ id: form.id, name: form.name, parentId: form.parentId || 0, sortOrder: form.sortOrder });
      ElMessage.success("更新成功");
    } else {
      await createDepartment({ name: form.name, parentId: form.parentId || 0, sortOrder: form.sortOrder });
      ElMessage.success("创建成功");
    }
    dialogVisible.value = false;
    fetchDepartments();
  } catch (e) { /* ignore */ }
  finally { saving.value = false; }
}

async function handleDelete(id) {
  await ElMessageBox.confirm("确认删除该部门？", "警告", { type: "warning" });
  await deleteDepartment(id);
  ElMessage.success("删除成功");
  fetchDepartments();
}
</script>
