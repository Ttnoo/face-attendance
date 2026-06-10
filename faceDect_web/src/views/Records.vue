<template>
  <div class="records">
    <el-card>
      <template #header><h3>签到记录</h3></template>

      <el-form :inline="true" :model="query">
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="用户">
          <el-select v-model="query.userId" clearable placeholder="全部" style="width:160px">
            <el-option v-for="u in users" :key="u.id" :label="u.realName" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="records" border stripe style="width:100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="realName" label="姓名" width="120" />
        <el-table-column prop="departmentName" label="部门" width="120" />
        <el-table-column prop="checkInTime" label="签到时间" width="180" />
        <el-table-column prop="checkOutTime" label="签退时间" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'NORMAL' ? 'success' : row.status === 'LATE' ? 'warning' : 'danger'">
              {{ row.status === 'NORMAL' ? '正常' : row.status === 'LATE' ? '迟到' : '早退' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        style="margin-top:16px;justify-content:flex-end"
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="search"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { getRecords } from "@/api/attendance";
import { getUsers } from "@/api/user";

const records = ref([]);
const users = ref([]);
const total = ref(0);
const dateRange = ref([]);
const query = ref({ userId: null, page: 1, size: 10 });

onMounted(async () => {
  const res = await getUsers({ page: 1, size: 500 });
  users.value = res.data.records || [];
  search();
});

async function search() {
  if (dateRange.value?.length === 2) {
    query.value.startDate = dateRange.value[0];
    query.value.endDate = dateRange.value[1];
  } else {
    query.value.startDate = null;
    query.value.endDate = null;
  }
  try {
    const res = await getRecords(query.value);
    records.value = res.data.records || [];
    total.value = res.data.total || 0;
  } catch (e) { /* ignore */ }
}

function reset() {
  dateRange.value = [];
  query.value = { userId: null, page: 1, size: 10 };
  search();
}
</script>
