import { createRouter, createWebHistory } from "vue-router";

const routes = [
  { path: "/login", name: "Login", component: () => import("@/views/Login.vue"), meta: { title: "登录" } },
  {
    path: "/",
    component: () => import("@/components/Layout.vue"),
    redirect: "/dashboard",
    children: [
      { path: "dashboard", name: "Dashboard", component: () => import("@/views/Dashboard.vue"), meta: { title: "仪表盘" } },
      { path: "face/register", name: "FaceRegister", component: () => import("@/views/FaceRegister.vue"), meta: { title: "人脸注册" } },
      { path: "attendance", name: "Attendance", component: () => import("@/views/Attendance.vue"), meta: { title: "签到签退" } },
      { path: "records", name: "Records", component: () => import("@/views/Records.vue"), meta: { title: "签到记录" } },
      { path: "users", name: "Users", component: () => import("@/views/Users.vue"), meta: { title: "用户管理", role: "ADMIN" } },
      { path: "departments", name: "Departments", component: () => import("@/views/Departments.vue"), meta: { title: "部门管理", role: "ADMIN" } },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem("token");
  if (to.path !== "/login" && !token) {
    next("/login");
  } else {
    next();
  }
});

export default router;
