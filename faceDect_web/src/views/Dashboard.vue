<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6" v-for="card in cards" :key="card.label">
        <el-card shadow="hover" :body-style="{ padding: '20px' }">
          <div class="stat-card">
            <el-icon :size="36" :color="card.color"><component :is="card.icon" /></el-icon>
            <div class="stat-info">
              <div class="stat-num">{{ card.value }}</div>
              <div class="stat-label">{{ card.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="welcome-card" style="margin-top:20px">
      <h3>欢迎使用人脸识别签到系统</h3>
      <p style="color:#999;margin-top:8px">请确保已注册人脸信息后再进行签到操作。</p>
      <el-divider />
      <el-row :gutter="20">
        <el-col :span="12">
          <p><strong>今日签到率：</strong>{{ stats.checkInRate?.toFixed(1) || 0 }}%</p>
        </el-col>
        <el-col :span="12">
          <p><strong>系统用户总数：</strong>{{ stats.totalUsers || 0 }}</p>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { getStatistics } from "@/api/attendance";

const stats = ref({});

const cards = ref([
  { label: "今日签到", value: 0, icon: "UserFilled", color: "#409EFF" },
  { label: "用户总数", value: 0, icon: "Avatar", color: "#67C23A" },
  { label: "部门数量", value: 0, icon: "OfficeBuilding", color: "#E6A23C" },
  { label: "签到率", value: "0%", icon: "TrendCharts", color: "#F56C6C" },
]);

onMounted(async () => {
  try {
    const res = await getStatistics();
    stats.value = res.data;
    cards.value[0].value = res.data.todayCheckIns || 0;
    cards.value[1].value = res.data.totalUsers || 0;
    cards.value[2].value = res.data.totalDepartments || 0;
    cards.value[3].value = (res.data.checkInRate || 0).toFixed(1) + "%";
  } catch (e) { /* ignore */ }
});
</script>

<style scoped>
.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
}
.stat-num {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}
.stat-label {
  color: #999;
  font-size: 14px;
}
.welcome-card h3 {
  color: #333;
}
</style>
