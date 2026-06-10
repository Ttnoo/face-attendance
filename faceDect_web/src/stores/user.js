import { ref } from "vue";
import { defineStore } from "pinia";

export const useUserStore = defineStore("user", () => {
  const token = ref(localStorage.getItem("token") || "");
  const userId = ref(Number(localStorage.getItem("userId")) || null);
  const username = ref(localStorage.getItem("username") || "");
  const realName = ref(localStorage.getItem("realName") || "");
  const role = ref(localStorage.getItem("role") || "");

  function setLogin(data) {
    token.value = data.token;
    userId.value = data.userId;
    username.value = data.username;
    realName.value = data.realName;
    role.value = data.role;
    localStorage.setItem("token", data.token);
    localStorage.setItem("userId", data.userId);
    localStorage.setItem("username", data.username);
    localStorage.setItem("realName", data.realName);
    localStorage.setItem("role", data.role);
  }

  function logout() {
    token.value = "";
    userId.value = null;
    username.value = "";
    realName.value = "";
    role.value = "";
    localStorage.clear();
  }

  function isAdmin() {
    return role.value === "ADMIN";
  }

  return { token, userId, username, realName, role, setLogin, logout, isAdmin };
});
