import request from "@/utils/request";

export function registerFace(data) {
  return request({ url: "/faces/register", method: "post", data });
}
export function recognizeFace(data) {
  return request({ url: "/faces/recognize", method: "post", data });
}
export function checkFace(userId) {
  return request({ url: `/faces/check/${userId}`, method: "get" });
}
export function deleteFace(userId) {
  return request({ url: `/faces/${userId}`, method: "delete" });
}
