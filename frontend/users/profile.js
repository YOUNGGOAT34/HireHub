
import {api,clearToken,getToken} from "../utils/api.js"
import { formatEnum } from "../utils/utils.js"

if(!getToken()){
     window.location.href="../auth/index.html?redirect=../profile/profile.js"
}
//view mode
const profileNameE1=document.getElementById("profile-name")
const bioDisplayE1=document.getElementById("profile-bio-display")
const viewSection=document.getElementById("view-section")
//edit mode and controls
const editSection=document.getElementById("edit-section")
const editBtn=document.getElementById("edit-profile-btn")
const cancelEditBtn=document.getElementById("cancel-edit-btn")
const avatarActions=document.getElementById("avatar-actions")
const logoutBtn=document.getElementById("logout-btn")
const profileForm=document.getElementById("profile-form")
const formStatus=document.getElementById("form-status")
const saveBtn=document.getElementById("save-btn")
//form inputs
const firstNameInput=document.getElementById("firstName")
const lastNameInput=document.getElementById("lastName")
const emailInput=document.getElementById("email")
const usernameInput=document.getElementById("username")
const bioInput=document.getElementById("bio")
const bioCountE1=document.getElementById("bio-count")

let currentProfile=null

function renderProfile(data){
       currentProfile=data;
       
       const fullName=[data.firstName,data.lastName].filter(Boolean).join(" ") || data.username
       profileNameE1.textContent=fullName
       //show view section only if summary is not null
       if(data.summary && data.summary.trim()){
              bioDisplayE1.textContent=data.summary
              viewSection.classList.remove("hidden")
       }

    
       //pre-fill edit forms
       firstNameInput.value=data.firstName?? "first name"
       lastNameInput.value=data.lastName??"last name"
       emailInput.value=data.email?? "example@gmail.com"
       usernameInput.value=data.username?? "username"
       const searchStatus=formatEnum(data.searchStatus)
       saveBtn.disabled=true
}

function enterEditMode(){
      viewSection.classList.add("hidden")
      editSection.classList.remove("hidden")
      avatarActions.classList.remove("hidden")
      editBtn.classList.add("hidden")
}
function exitEditMode(){
     editSection.classList.add("hidden")
     avatarActions.classList.add("hidden")
     viewSection.classList.remove("hidden")
     avatarActions.hidden=true
     editBtn.classList.remove("hidden")

     if(currentProfile){
         renderProfile(currentProfile)
     }
}
editBtn.addEventListener("click",enterEditMode);
cancelEditBtn.addEventListener("click",()=>{
       exitEditMode()
})
logoutBtn.addEventListener("click",()=>{
       clearToken()
       window.location.href="../auth/index.html";
})


bioInput.addEventListener("input",()=>{
      bioCountE1.textContent=bioInput.value.length
      saveBtn.disabled=false
});


[firstNameInput,lastNameInput,usernameInput,emailInput].forEach((input)=>{
         input.addEventListener("input",()=>{
               saveBtn.disabled=false
         })
})

async function init(){
     try{
          const data=await api.get("/users/me/profile",{auth:true})
          renderProfile(data)
     }catch(error){
         console.log(error)
     }
}
init()
