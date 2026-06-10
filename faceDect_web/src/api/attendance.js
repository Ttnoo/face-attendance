import request from "@/utils/request";

export function checkIn(data) {
  return request({ url: "/attendance/check-in", method: "post", data });
}
export function checkOut(data) {
  return request({ url: "/attendance/check-out", method: "post", data });
}
export function getRecords(params) {
  return request({ url: "/attendance/records", method: "get", params });
}
export function getTodayStatus(userId) {
  return request({ url: "/attendance/today-status", method: "get", params: { userId } });
}
export function getStatistics() {
  return request({ url: "/attendance/statistics", method: "get" });
}
