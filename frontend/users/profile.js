
import {api,clearToken,getToken} from "../utils/api.js"
import { formatEnum } from "../utils/utils.js"

if(!getToken()){
     window.location.href="../auth/index.html?redirect=../profile/profile.js"
}


const STATUS_LABELS={
    ACTIVELY_LOOKING:"Actively looking",
    OPEN_TO_OFFERS:"Open to offers",
    NOT_LOOKING:"Not looking"
}

//card 1 elements
const userView=document.getElementById("user-view")
const userForm=document.getElementById("user-form")
const editUserBtn=document.getElementById("edit-user-btn")
const cancelUserBtn=document.getElementById("cancel-user-btn")
const avatarActions=document.getElementById("avatar-actions")

const profileNameEl=document.getElementById("profile-name")
const firstNameInput=document.getElementById("firstName")
const lastNameInput=document.getElementById("lastName")
const usernameInput=document.getElementById("username")
const emailInput=document.getElementById("email")

//card 2 elements
const profileView=document.getElementById("profile-view")
const profileForm=document.getElementById("profile-form") 
const editProfileBtn=document.getElementById("edit-profile-btn")
const cancelProfileBtn=document.getElementById("cancel-profile-btn")

const emptyMessageEl=document.getElementById("profile-empty-msg")
const statusDisplayEl=document.getElementById("profile-status-display")
const headlineDisplayEl=document.getElementById("profile-headline-display")
const summaryDisplayEl=document.getElementById("profile-summary-display")

const headlineInput=document.getElementById("headline")
const searchStatusInput=document.getElementById("searchStatus")
const summaryInput=document.getElementById("summary")
const summaryCountEl=document.getElementById("summary-count")

//account elements
const logoutBtn=document.getElementById("logout-btn")
const deleteBtn=document.getElementById("delete-btn")
const deleteDialog=document.getElementById("delete-dialog")
const cancelDeleteBtn=document.getElementById("cancel-delete")
const confirmDeleteBtn=document.getElementById("confirm-delete")

let currentProfile=null


function renderUserCard(data){
       const fullName=[data.firstName,data.lastName].filter(Boolean).join(" ") || data.username
       profileNameEl.textContent=fullName

       firstNameInput.value= data.firstName ?? ""
       lastNameInput.value=data.lastName ?? ""
       usernameInput.value=data.username ?? ""
       emailInput.value=data.email ?? ""
}

function renderProfileCard(data){
       const hasHeadline=Boolean(data.headline?.trim)
       
}

// function enterUserEditMode(){
//       viewSection.classList.add("hidden")
//       editSection.classList.remove("hidden")
//       avatarActions.classList.remove("hidden")
//       editBtn.classList.add("hidden")
// }
// function exitUserEditMode(){
//      editSection.classList.add("hidden")
//      avatarActions.classList.add("hidden")
//      viewSection.classList.remove("hidden")
//      avatarActions.hidden=true
//      editBtn.classList.remove("hidden")
//      if(currentProfile){
//          renderProfile(currentProfile)
//      }
// }


async function init(){
     try{
          const data=await api.get("/users/me/profile",{auth:true})
          renderUserCard(data)
          console.log(data)
     }catch(error){
         console.log(error)
     }
}
init()
