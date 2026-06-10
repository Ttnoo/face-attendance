<template>
  <div class="camera-capture">
    <div class="camera-container">
      <video ref="videoRef" autoplay playsinline class="camera-video"></video>
      <canvas ref="canvasRef" class="camera-canvas"></canvas>
    </div>

    <div class="camera-actions" v-if="!capturedImage">
      <el-button v-if="!streaming" type="primary" @click="startCamera">
        <el-icon><VideoCamera /></el-icon> 打开摄像头
      </el-button>
      <el-button v-else type="success" @click="capture">
        <el-icon><Camera /></el-icon> 拍照
      </el-button>
      <el-button v-if="streaming" type="info" @click="stopCamera">
        <el-icon><VideoPause /></el-icon> 关闭摄像头
      </el-button>
    </div>

    <div class="preview" v-if="capturedImage">
      <h4>拍照预览</h4>
      <img :src="capturedImage" alt="预览" class="preview-img" />
      <div class="preview-actions">
        <el-button @click="retake">
          <el-icon><Refresh /></el-icon> 重新拍照
        </el-button>
        <el-button type="primary" @click="confirm">
          <el-icon><Check /></el-icon> 确认上传
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onUnmounted } from "vue";

const videoRef = ref(null);
const canvasRef = ref(null);
const streaming = ref(false);
const capturedImage = ref(null);

let stream = null;
const emit = defineEmits(["captured"]);

async function startCamera() {
  try {
    stream = await navigator.mediaDevices.getUserMedia({
      video: { width: 640, height: 480, facingMode: "user" },
    });
    videoRef.value.srcObject = stream;
    streaming.value = true;
  } catch (err) {
    ElMessage.error("无法访问摄像头: " + err.message);
  }
}

function stopCamera() {
  if (stream) {
    stream.getTracks().forEach((t) => t.stop());
    stream = null;
    streaming.value = false;
  }
}

function capture() {
  const video = videoRef.value;
  const canvas = canvasRef.value;
  canvas.width = video.videoWidth;
  canvas.height = video.videoHeight;
  const ctx = canvas.getContext("2d");
  ctx.drawImage(video, 0, 0);
  capturedImage.value = canvas.toDataURL("image/jpeg", 0.9);
}

function retake() {
  capturedImage.value = null;
}

function confirm() {
  emit("captured", capturedImage.value);
  capturedImage.value = null;
}

onUnmounted(() => {
  stopCamera();
});
</script>

<style scoped>
.camera-capture {
  text-align: center;
}
.camera-container {
  position: relative;
  width: 100%;
  max-width: 640px;
  margin: 0 auto;
  border-radius: 8px;
  overflow: hidden;
  background: #000;
}
.camera-video {
  width: 100%;
  display: block;
}
.camera-canvas {
  display: none;
}
.camera-actions {
  margin-top: 16px;
  display: flex;
  gap: 12px;
  justify-content: center;
}
.preview {
  margin-top: 16px;
}
.preview-img {
  max-width: 400px;
  border-radius: 8px;
  border: 2px solid #eee;
}
.preview-actions {
  margin-top: 12px;
  display: flex;
  gap: 12px;
  justify-content: center;
}
</style>
