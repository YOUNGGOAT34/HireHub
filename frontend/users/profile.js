
import {api,clearToken,getToken} from "../utils/api.js"
import { formatEnum ,setFormMessage,validateEmail,validateName,setupFormValidation,clearError} from "../utils/utils.js"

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
const summarySectionEl=document.getElementById("profile-summary-section")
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

let currentData=null
const saveUserBtn=document.getElementById("save-user-btn")
const refreshSaveBtn=setupFormValidation(
     userForm,saveUserBtn,[
          {input:firstNameInput,validate:(el,silent)=>validateName(el,"First name",silent)},
          {input:lastNameInput,validate:(el,silent)=>validateName(el,"Last name",silent)},
          {input:emailInput,validate:validateEmail},
          {input:usernameInput,validate:(el,silent)=>validateName(el,"username",silent)}
     ]  
);

function renderUserCard(data){
       const fullName=[data.firstName,data.lastName].filter(Boolean).join(" ") || data.username
       profileNameEl.textContent=fullName
       firstNameInput.value= data.firstName ?? ""
       lastNameInput.value=data.lastName ?? ""
       usernameInput.value=data.username ?? ""
       emailInput.value=data.email ?? ""
}
function renderProfileCard(data){
       const hasHeadline=Boolean(data.headline?.trim())
       const hasStatus=Boolean(data.searchStatus?.trim())
       const hasSummary=Boolean(data.summary?.trim())
       const hasAnyProfile=hasHeadline || hasSummary
       emptyMessageEl.classList.toggle("hidden",hasAnyProfile)
        
       if(hasStatus){
            statusDisplayEl.textContent=STATUS_LABELS[data.searchStatus]
            statusDisplayEl.classList.remove("hidden")
       }else{
             statusDisplayEl.classList.add("hidden")
       }

      if(hasHeadline){
         headlineDisplayEl.textContent=data.headline
         headlineDisplayEl.classList.remove("hidden")
      }else{
          headlineDisplayEl.classList.add("hidden")
      }
      if(hasSummary){
        //  console.log(data.summary)
         console.log(summaryDisplayEl)
         summaryDisplayEl.textContent=data.summary
         summarySectionEl.classList.remove("hidden")
      }else{
          summaryDisplayEl.classList.add("hidden")
      }
      headlineInput.value=data.headline ?? ""
      summaryInput.value=data.summary ?? ""
      searchStatusInput.value=data.searchStatus ?? ""
      summaryCountEl.textContent=summaryInput.value.length
}

editUserBtn.addEventListener(("click"),()=>{
        userView.classList.remove("hidden")
        userForm.classList.remove("hidden")
        editUserBtn.classList.add("hidden")
        firstNameInput.focus()
        if(avatarActions){
             avatarActions.hidden=false
        }
})
cancelUserBtn.addEventListener(("click"),()=>{
        userForm.classList.add("hidden")
        editUserBtn.classList.remove("hidden")
        if(avatarActions){
             avatarActions.hidden=true
        }
        if(currentData) renderUserCard(currentData)
})

userForm?.addEventListener("submit",async (e)=>{
       e.preventDefault()
       const payload={
                    firstName:firstNameInput.value.trim(),
                    lastName:lastNameInput.value.trim(),
                    email:emailInput.value.trim(),
                    username:usernameInput.value.trim()
                }
       try{
            await api.put("/users/me",
                 payload,
                {auth:true}
            )
            currentData={...currentData,...payload}
            renderUserCard(currentData)
            cancelUserBtn.click()
       }catch(error){
           const formMessage=document.getElementById("user-form-message")
           setFormMessage(formMessage,error.message,"error")
       }finally{
            refreshSaveBtn()
       }
})
editProfileBtn?.addEventListener("click",()=>{
       profileView.classList.add("hidden")
       profileForm.classList.remove("hidden")
       editProfileBtn.classList.add("hidden")
       headlineInput.focus()
})

cancelProfileBtn?.addEventListener("click",()=>{
       profileView.classList.remove("hidden")
       profileForm.classList.add("hidden")
       editProfileBtn.classList.remove("hidden")
       if(currentData) renderProfileCard(currentData)
})
summaryInput?.addEventListener("input",()=>{
        summaryCountEl.textContent=summaryInput.value.length
})

deleteBtn?.addEventListener("click",()=>deleteDialog.showModal())
cancelDeleteBtn?.addEventListener("click",()=>deleteDialog.close())

logoutBtn?.addEventListener("click",()=>{
        clearToken()
       window.location.href="../auth/index.html"
})

profileForm?.addEventListener("submit",async (event)=>{
       event.preventDefault()
       const payload={
          headline:headlineInput.value?.trim() || null,
               summary: summaryInput.value?.trim() || null,
               searchStatus:searchStatusInput.value || null
       }
       
       try{
          await api.put("/users/me/profile",payload,{auth:true})
          currentData={...currentData,...payload}
          renderProfileCard(payload)
          cancelProfileBtn.click()
       }catch(error){
           const formMessage=document.getElementById("profile-form-message")
           setFormMessage(formMessage,error.message,"error")
       }
})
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
          renderProfileCard(data)
     }catch(error){
         const formMessage=document.getElementById("user-form-message")
          setFormMessage(formMessage,error.message,"error")
     }
}
init()

