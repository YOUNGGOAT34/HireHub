
import { getToken, clearToken } from "../utils/api.js"

const loginLink = document.getElementById("login-link")
const logoutBtn = document.getElementById("logout-btn")
const navProfileLink=document.getElementById("nav-profile-link")
const navAvatarImg=document.getElementById("nav-avatar-img")
const navAvatarPlaceholder=document.getElementById("nav-avatar-placeholder")


if (getToken()) {
      loginLink.classList.add("hidden")
      logoutBtn.classList.remove("hidden")
      navProfileLink.classList.remove("hidden")
}
logoutBtn.addEventListener("click", function () {
      clearToken()
      window.location.reload()
})


