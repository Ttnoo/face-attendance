import request from "@/utils/request";

export function getDepartments() {
  return request({ url: "/departments", method: "get" });
}
export function getDepartment(id) {
  return request({ url: `/departments/${id}`, method: "get" });
}
export function createDepartment(data) {
  return request({ url: "/departments", method: "post", data });
}
export function updateDepartment(data) {
  return request({ url: "/departments", method: "put", data });
}
export function deleteDepartment(id) {
  return request({ url: `/departments/${id}`, method: "delete" });
}
