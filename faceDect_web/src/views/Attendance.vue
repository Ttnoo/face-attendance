<template>
  <div class="attendance-page">
    <el-card>
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <h3>签到 / 签退</h3>
          <el-tag v-if="todayRecord" :type="todayRecord.checkOutTime ? 'success' : 'warning'">
            {{ todayRecord.checkOutTime ? '今日已完成签到签退' : '今日已签到，未签退' }}
          </el-tag>
          <el-tag v-else type="info">今日未签到</el-tag>
        </div>
      </template>

      <div class="check-actions">
        <el-button
          type="primary"
          size="large"
          :disabled="!!todayRecord"
          @click="mode = 'in'; showCamera = true"
        >
          <el-icon><Clock /></el-icon> 签 到
        </el-button>
        <el-button
          type="success"
          size="large"
          :disabled="!todayRecord || !!todayRecord?.checkOutTime"
          @click="mode = 'out'; showCamera = true"
        >
          <el-icon><CircleCheck /></el-icon> 签 退
        </el-button>
      </div>

      <div v-if="showCamera" class="camera-section">
        <el-divider />
        <h4 style="text-align:center;margin-bottom:16px">{{ mode === 'in' ? '请面对摄像头进行签到' : '请面对摄像头进行签退' }}</h4>
        <CameraCapture @captured="handleAttendance" />
        <div style="text-align:center;margin-top:12px">
          <el-button @click="showCamera = false">取消</el-button>
        </div>
      </div>

      <div v-if="checkResult" class="result-section">
        <el-divider />
        <el-result
          :icon="checkResult.success ? 'success' : 'error'"
          :title="checkResult.success ? (mode === 'in' ? '签到成功' : '签退成功') : '识别失败'"
          :sub-title="checkResult.message"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { ElMessage } from "element-plus";
import { useUserStore } from "@/stores/user";
import { checkIn, checkOut, getTodayStatus } from "@/api/attendance";
import CameraCapture from "@/components/CameraCapture.vue";

const userStore = useUserStore();
const showCamera = ref(false);
const mode = ref("in");
const todayRecord = ref(null);
const checkResult = ref(null);

onMounted(async () => {
  await loadTodayStatus();
});

async function loadTodayStatus() {
  try {
    const res = await getTodayStatus(userStore.userId);
    todayRecord.value = res.data;
  } catch (e) { /* ignore */ }
}

async function handleAttendance(imageBase64) {
  showCamera.value = false;
  try {
    const api = mode.value === "in" ? checkIn : checkOut;
    await api({ imageBase64 });
    checkResult.value = {
      success: true,
      message: `${mode.value === "in" ? "签到" : "签退"}成功！${userStore.realName}，${new Date().toLocaleTimeString()}`,
    };
    await loadTodayStatus();
  } catch (e) {
    checkResult.value = {
      success: false,
      message: e.message || "识别失败，请重试",
    };
  }
}
</script>

<style scoped>
.check-actions {
  display: flex;
  gap: 20px;
  justify-content: center;
  padding: 30px 0;
}
.camera-section, .result-section {
  margin-top: 16px;
}
</style>
