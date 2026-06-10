<template>
  <div class="face-register">
    <el-card>
      <template #header><h3>人脸注册</h3></template>

      <el-form :model="form" label-width="100px">
        <el-form-item label="选择用户">
          <el-select v-model="form.userId" filterable placeholder="请选择用户" style="width:300px">
            <el-option v-for="u in users" :key="u.id" :label="`${u.realName} (${u.username})`" :value="u.id" />
          </el-select>
        </el-form-item>
      </el-form>

      <el-tabs v-model="activeTab" type="border-card">
        <el-tab-pane label="上传照片" name="upload">
          <div class="upload-area">
            <div v-if="!uploadPreview" class="upload-box">
              <input
                ref="fileInput"
                type="file"
                accept="image/*"
                style="display:none"
                @change="handleFileSelect"
              />
              <el-button type="primary" size="large" @click="$refs.fileInput.click()">
                <el-icon><Upload /></el-icon> 选择照片文件
              </el-button>
              <p class="upload-hint">支持 JPG、PNG 格式，请选择清晰正面照</p>
            </div>
            <div v-else class="preview-section">
              <img :src="uploadPreview" alt="预览" class="preview-img" />
              <div class="preview-actions">
                <el-button @click="clearUpload">
                  <el-icon><Refresh /></el-icon> 重新选择
                </el-button>
                <el-button type="primary" @click="submitUpload" :loading="uploading">
                  <el-icon><Check /></el-icon> 确认注册
                </el-button>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="摄像头拍照" name="camera">
          <CameraCapture @captured="handleCaptured" />
        </el-tab-pane>
      </el-tabs>

      <el-divider />
      <el-alert type="info" :closable="false" show-icon title="提示">
        请确保拍摄或上传清晰正面照，光线充足，面部无遮挡。
      </el-alert>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { ElMessage } from "element-plus";
import { getUsers } from "@/api/user";
import { registerFace } from "@/api/face";
import CameraCapture from "@/components/CameraCapture.vue";

const users = ref([]);
const form = ref({ userId: null });
const activeTab = ref("upload");
const uploadPreview = ref(null);
const uploadFileBase64 = ref(null);
const uploading = ref(false);
const fileInput = ref(null);

onMounted(async () => {
  try {
    const res = await getUsers({ page: 1, size: 500 });
    users.value = res.data.records || [];
  } catch (e) { /* ignore */ }
});

function handleFileSelect(e) {
  const file = e.target.files[0];
  if (!file) return;
  if (!file.type.startsWith("image/")) {
    ElMessage.warning("请选择图片文件");
    return;
  }
  const reader = new FileReader();
  reader.onload = (ev) => {
    uploadPreview.value = ev.target.result;
    uploadFileBase64.value = ev.target.result;
  };
  reader.readAsDataURL(file);
  // reset input so same file can be re-selected
  e.target.value = "";
}

function clearUpload() {
  uploadPreview.value = null;
  uploadFileBase64.value = null;
}

async function submitUpload() {
  await doRegister(uploadFileBase64.value);
  clearUpload();
}

async function handleCaptured(imageBase64) {
  await doRegister(imageBase64);
}

async function doRegister(imageBase64) {
  if (!form.value.userId) {
    ElMessage.warning("请先选择用户");
    return;
  }
  uploading.value = true;
  try {
    await registerFace({ userId: form.value.userId, imageBase64 });
    ElMessage.success("人脸注册成功！");
  } catch (e) {
    // error handled by interceptor
  } finally {
    uploading.value = false;
  }
}
</script>

<style scoped>
.upload-area {
  text-align: center;
  padding: 20px 0;
}
.upload-box {
  padding: 40px;
  border: 2px dashed #dcdfe6;
  border-radius: 8px;
}
.upload-hint {
  margin-top: 12px;
  color: #999;
  font-size: 13px;
}
.preview-section {
  text-align: center;
}
.preview-img {
  max-width: 400px;
  max-height: 400px;
  border-radius: 8px;
  border: 2px solid #eee;
}
.preview-actions {
  margin-top: 16px;
  display: flex;
  gap: 12px;
  justify-content: center;
}
</style>
