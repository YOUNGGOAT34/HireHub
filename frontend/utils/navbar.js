
import { getToken, clearToken } from "./api.js"

const loginLink = document.getElementById("login-link")
const logoutBtn = document.getElementById("logout-btn")
const navProfileLink=document.getElementById("nav-profile-link")

if (getToken()) {
      loginLink.classList.add("hidden")
      logoutBtn.classList.remove("hidden")
      navProfileLink.classList.remove("hidden")
}
logoutBtn.addEventListener("click", function () {
      clearToken()
      const currentPage=window.location.pathname.split("/").pop()
      if(currentPage==="people.html"){
             window.location.href="../jobs/jobs.html"
             return
      }
      window.location.reload()
})


