
import {api,clearToken,getToken} from "../utils/api.js"
import { setFormMessage,validateEmail,validateName,showPageMessage,hidePageMessage,setupFormValidation,formatMonthYear} from "../utils/utils.js"
import { STATUS_LABELS } from "../utils/utils.js"

if(!getToken()){
     window.location.href="../auth/index.html?redirect=../profile/profile.html"
}

const navLogoutBtn=document.getElementById("nav-logout-btn")
navLogoutBtn?.addEventListener("click",()=>{
         clearToken();
         window.location.href="../auth/index.html?redirect=../profile/profile.html"
})

const backLink=document.querySelector(".back-link")
if(backLink){
      if(document.referrer && document.referrer.startsWith(window.location.origin)){
          if(document.referrer.includes("jobs")){
                if(document.referrer.includes("recommended")){
                     backLink.textContent="← Back to recommended jobs"
                }else{
                     backLink.textContent="← Back to jobs"
                }
          }else if(document.referrer.includes("people")){
                backLink.textContent="← Back to people"
          }else{
               backLink.textContent="← Back"
          }
          backLink.addEventListener("click",(event)=>{
               event.preventDefault()
               history.back()
          })
       }
}

//card 1 elements
const userView=document.getElementById("user-view")
const userForm=document.getElementById("user-form")
const editUserBtn=document.getElementById("edit-user-btn")

const cancelUserBtn=document.getElementById("cancel-user-btn")
const avatarActions=document.getElementById("avatar-actions")

const profileNameEl=document.getElementById("profile-name")
const profileEmailEl=document.getElementById("profile-email")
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
const logoutBtn=document.getElementById("account-logout-btn")
const deleteBtn=document.getElementById("delete-btn")
const deleteDialog=document.getElementById("delete-dialog")
const cancelDeleteBtn=document.getElementById("cancel-delete")
const deleteDialogError=document.getElementById("delete-dialog-error")
const confirmDeleteBtn=document.getElementById("confirm-delete")

let currentData=null
function buildState(data){
       const {summary={},skills,experience,education}=data
       return{
               user:{
                     firstName:summary.firstName,
                     lastName:summary.lastName,
                     username:summary.username,
                     email:summary.email,
               },
               profile:{
                      headline: summary.headline ?? "",
                      searchStatus:summary.searchStatus,
                      summary:summary.summary ?? ""
               },

               skills:skills ?? [],
               experience:experience ?? [],
               education :education ?? [],

       }
}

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
       editUserBtn.hidden=false
       const fullName=[data.firstName,data.lastName].filter(Boolean).join(" ") || data.username
       profileNameEl.textContent=fullName
       profileEmailEl.textContent=data.email ?? ""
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
       emptyMessageEl.hidden=hasAnyProfile
       profileView.hidden=false
       if(hasStatus){
            statusDisplayEl.textContent=STATUS_LABELS[data.searchStatus]
            statusDisplayEl.hidden=false
       }

      if(hasHeadline){
         headlineDisplayEl.textContent=data.headline
         headlineDisplayEl.hidden=false
      }

      if(hasSummary){
         summaryDisplayEl.textContent=data.summary
         summarySectionEl.hidden=false
      }
      headlineInput.value=data.headline ?? ""
      summaryInput.value=data.summary ?? ""
      searchStatusInput.value=data.searchStatus ?? ""
      summaryCountEl.textContent=summaryInput.value.length
}
//personal details section
editUserBtn.addEventListener(("click"),()=>{
        userForm.hidden=false
        editUserBtn.hidden=true
        firstNameInput.focus()
        if(avatarActions){
             avatarActions.hidden=false
        }
})
cancelUserBtn.addEventListener(("click"),()=>{
        userForm.hidden=true
        editUserBtn.hidden=false
        if(avatarActions){
             avatarActions.hidden=true
        }
  
        if(currentData) renderUserCard(currentData.user)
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
            currentData.user={...currentData.user,...payload}
            renderUserCard(currentData.user)
            cancelUserBtn.click()
       }catch(error){
           const formMessage=document.getElementById("user-form-message")
           const pageMessage=document.getElementById("profile-message")
           showPageMessage()
           setFormMessage(formMessage,error.message,"error")
       }finally{
            refreshSaveBtn()
       }
})
//profile section
editProfileBtn?.addEventListener("click",()=>{
       profileView.classList.add("hidden")
       profileForm.hidden=false
       editProfileBtn.classList.add("hidden")
       headlineInput.focus()
})

cancelProfileBtn?.addEventListener("click",()=>{
       profileView.classList.remove("hidden")
       profileForm.hidden=true
       editProfileBtn.classList.remove("hidden")
       if(currentData) renderProfileCard(currentData.profile)
})
summaryInput?.addEventListener("input",()=>{
        summaryCountEl.textContent=summaryInput.value.length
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
          currentData.profile={...currentData.profile,...payload}
          renderProfileCard(payload)
          cancelProfileBtn.click()
       }catch(error){
           const formMessage=document.getElementById("profile-form-message")
           setFormMessage(formMessage,error.message,"error")
       }
})

//skills section
const skillForm=document.getElementById("skill-form")
const addSkillBtn=document.getElementById("add-skill")
const skillInput=document.getElementById("skill-input")
const skillError=document.getElementById("skill-error")


const skillList=document.getElementById("skills-list")
const emptySkillEl=document.getElementById("skills-empty")
skillList?.addEventListener("click",async (event)=>{
          const removeBtn=event.target.closest(".chip-remove")
          if(!removeBtn) return
          removeBtn.disabled=true
          const chip=removeBtn.closest(".chip")
          const skillId=Number(chip.dataset.skillId)
          
          try{
              await api.delete(`/users/me/skills/${skillId}`,{auth:true})
              currentData={
                  ...currentData,
                  skills:[
                         ...(currentData.skills ?? []).filter(skill=>skill.skillId !==skillId)
                  ]
              }
              chip.remove()
              emptySkillEl.hidden=currentData.skills.length!==0
          }catch(error){
                removeBtn.disabled=false
                setFormMessage(skillError,error.message,"error")
          }
})

function renderSkillsCard(skills){
        
        if(skills.length===0){
            if(emptySkillEl){
                emptySkillEl.hidden=false
            }
               skillList?.replaceChildren()
               return 
        }
        if(emptySkillEl){
            emptySkillEl.hidden=true
        }
       
      skillList.replaceChildren(...skills.map(createChip))
        
  
}

function createChip(skill){
         
         const li=document.createElement("li")
         li.className="chip"
         li.dataset.skillId=skill.skillId
         const span=document.createElement("span")
         span.textContent=skill.skillName
         const button=document.createElement("button")
         button.type="button"
         button.className="chip-remove"
         button.setAttribute("aria-label",`Remove ${skill.skillName}`)
         button.textContent='×'
         li.append(span,button)
         return li
}

const updateAddSkillButtonState=()=>{
      if(addSkillBtn && skillInput){
         addSkillBtn.disabled=skillInput.value.trim().length===0
      }
}
skillInput?.addEventListener("input",updateAddSkillButtonState)

skillInput?.addEventListener("focus",()=>{
       skillError.textContent=''
})
skillForm?.addEventListener("submit",async (event)=>{
        event.preventDefault()
        const skillName=skillInput.value.trim()
        if(!skillName) return
        if(currentData.skills.some(s=>s.skillName.toLowerCase()===skillName.toLowerCase())){
              setFormMessage(skillError,"You already added this skill.","error")
              return
        }
        addSkillBtn.disabled=true
        try{
            const response=await api.post("/users/me/skills",
                {name:skillName}
                ,{auth:true})
         
            currentData={...currentData,
                skills:[
                 ...(currentData.skills ?? []),
                 response
            ]}
            emptySkillEl.hidden=true
            skillList.prepend(createChip(response))
            skillInput.value=''
            skillInput.focus()
        }catch(error){
            setFormMessage(skillError,error.message,"error")
        }finally{
              updateAddSkillButtonState()
        }
})

//experience
const experienceDialog=document.getElementById("experience-dialog")
const emptyExperience=document.getElementById("experience-empty")
const addExperienceBtn=document.getElementById("add-experience")
const experienceForm=document.getElementById("experience-form")
const isCurrentExperienceInput=document.getElementById("exp-current")
const saveExperienceBtn=document.getElementById("save-experience-btn")
const jobTitleInput=document.getElementById("exp-title")
const companyInput=document.getElementById("exp-company")
const locationInput=document.getElementById("exp-location")
const experienceStartDateInput=document.getElementById("exp-start")
const experienceEndDateInput=document.getElementById("exp-end")
const experienceDescriptionInput=document.getElementById("exp-desc")
const experienceError=document.getElementById("experience-error")
const refreshSaveExperienceBtn=setupFormValidation(
     experienceForm,saveExperienceBtn,[
          {input:jobTitleInput,validate:(el,silent)=>validateName(el,"Job title",silent)},
          {input:companyInput,validate:(el,silent)=>validateName(el,"Company name",silent)},
          {input:locationInput,validate:(el,silent)=>validateName(el,"location",silent)},
          {input:experienceStartDateInput,validate:(el,silent)=>validateName(el,"start date",silent)},
        //   {input:experienceEndDate,validate:(el,silent)=>validateName(el,"end date",silent)},
          {input:experienceDescriptionInput,validate:(el,silent)=>validateName(el,"description",silent)}
     ]  
);
 isCurrentExperienceInput.addEventListener("change",()=>{
        experienceEndDateInput.disabled=isCurrentExperienceInput.checked   
        if(isCurrentExperienceInput.checked) experienceEndDateInput.value="" 
        refreshSaveExperienceBtn() 
 })

 function createExperienceCard(experience){
       const li= createEntryCard({
             icon:"💼",
             title:experience.jobTitle,
             meta:[experience.companyName,experience.location].filter(Boolean)
             .join(" . "),
             startDate:experience.startDate,
             endDate:experience.endDate,
             isCurrent:experience.isCurrent,
             ariaSubject: `${experience.jobTitle} at ${experience.companyName}`
    });
    li.dataset.experienceId = experience.experienceId;
    li.querySelectorAll("button").forEach(btn => btn.dataset.experienceId = experience.experienceId);
    return li
 }

 let editingExperience=null
 const experienceList=document.getElementById("experience-list")
 const experienceDialogTitle=document.getElementById("experience-dialog-title")
 experienceList?.addEventListener("click",async (event)=>{
           const button=event.target.closest("button[data-action]")
           if(!button) return
            const experienceId=Number(button.dataset.experienceId)
            const experience=currentData.experience.find(exp=>exp.experienceId===Number(experienceId))
           if(button.dataset.action=="edit"){

               editingExperience=experienceId
                button.disabled=true
                jobTitleInput.value=experience.jobTitle ?? ""
                companyInput.value=experience.companyName ?? ""
                locationInput.value=experience.location ?? ""
                experienceEndDateInput.disabled=Boolean(experience.isCurrent)
                experienceStartDateInput.value=experience.startDate ?? ""
                experienceEndDateInput.value=experience.isCurrent? "":experience.endDate
                isCurrentExperienceInput.checked=Boolean(experience.isCurrent)
                experienceDialogTitle.textContent="Edit experience"
                experienceDescriptionInput.disabled=true
                experienceDialog.showModal()
                try{
                    const data=await api.get(`/users/profile/experiences/${experienceId}/description`,{auth:true})
                    experienceDescriptionInput.value=data
                    experienceDescriptionInput.disabled=false
                }catch(error){
                     setFormMessage(experienceError,error.message,"error") 
                }

                button.disabled=false
           }

           if(button.dataset.action=="delete"){
                openDeleteDialog(
                     {
                        title:"Delete experience?",
                        message:`Remove "${experience.jobTitle}" at ${experience.companyName}`,
                        onConfirm:async ()=>{
                                await api.delete(`/users/me/experiences/${experienceId}`)
                                currentData.experience=currentData.experience.filter((experience)=>Number(experience.experienceId)!==experienceId)
                                //the list that contained this experience
                                const li=button.closest("li.entry")
                                li.remove()
                                 emptyExperience.hidden=currentData.experience.length!==0  
                        }
                     }
                )
           }

 })
 function renderUserExperiences(experiences){
     if(experiences.length===0){
         emptyExperience.hidden=false
         return
        }
        emptyExperience.hidden=true
        experiences.forEach((experience)=>{
               experienceList.append(createExperienceCard(experience))
        })
 }

experienceForm.addEventListener("submit",async (event)=>{
       event.preventDefault()
       const formData=new FormData(experienceForm)
       const title=formData.get("title") || null
       const company=formData.get("company") || null
       const location=formData.get("location") || null
       const startDate=formData.get("startDate") || null
       const endDate=formData.get("endDate") || null
       const description=formData.get("description")
       experienceError.textContent=""
       saveExperienceBtn.disabled=true
       try{

        const payload={jobTitle:title.trim(),
                    description:description,
                    location:location,
                    companyName:company,
                    startDate:startDate,
                    endDate:endDate,
                    isCurrent:isCurrentExperienceInput.checked
               }
          
         if(editingExperience){
               
               await api.put(`/users/me/experiences/${editingExperience}`,
                 payload,
                {auth:true})
                currentData.experience=currentData.experience.map((item)=>
                item.experienceId===editingExperience ?{...item,...payload}:item)
               
                const oldCard=experienceList.querySelector(`li[data-experience-id="${editingExperience}"]`)
                oldCard.replaceWith(createExperienceCard({experienceId:editingExperience,...payload}))
                
         }else{
             const data=await api.post("/users/me/experiences",
                    payload
             ,{auth:true}) 
             
             currentData={
                  ...currentData,
                  experience:[
                             ...(currentData.experience??[]),
                             data
                  ]
             }
             
             emptyExperience.hidden=true
             experienceList.prepend(createExperienceCard(data))

         }
         experienceDialog.close()

       }catch(error){
           setFormMessage(experienceError,error.message,"error")
       }finally{
          saveExperienceBtn.disabled=false
         refreshSaveExperienceBtn()
       }
})
experienceDialog?.addEventListener("close",()=>{
         editingExperience=null;
         experienceForm.reset()
         experienceEndDateInput.disabled=false;
        experienceError.textContent=""
})


experienceDialog?.querySelector("[data-close]")?.addEventListener("click",()=>{
        experienceDialog.close()
})

addExperienceBtn.addEventListener("click",()=>{
          experienceDialog.showModal()
})

//education
const emptyEducation=document.getElementById("education-empty")
const educationList=document.getElementById("education-list")
const educationDialog=document.getElementById("education-dialog")
const addEducationBtn=document.getElementById("add-education")
const educationForm=document.getElementById("education-form")
const educationError=document.getElementById("education-error")
const saveEducationBtn=document.getElementById("save-education-btn")
const insitutionNameInput=document.getElementById("edu-school")
const degreeTypeInput=document.getElementById("edu-degree")
const fieldOfStudyInput=document.getElementById("edu-field")
const educationStartDateInput=document.getElementById("edu-start")
const educationEndDateInput=document.getElementById("edu-end")

const refreshSaveEducationBtn=setupFormValidation(
     educationForm,saveEducationBtn,[
          {input:insitutionNameInput,validate:(el,silent)=>validateName(el,"institution name",silent)},
          {input:degreeTypeInput,validate:(el,silent)=>validateName(el,"degree type",silent)},
          {input:fieldOfStudyInput,validate:(el,silent)=>validateName(el,"field of study",silent)},
          {input:educationStartDateInput,validate:(el,silent)=>validateName(el,"start date",silent)},
          {input:educationEndDateInput,validate:(el,silent)=>validateName(el,"end date",silent)}
     ]  
);
function renderUserEducation(educations){
        if(educations.length===0){
             emptyEducation.hidden=false
             return
        }
        emptyEducation.hidden=true
        educations.forEach((education)=>{
               educationList.append(createEducationCard(education))
        })   
}

addEducationBtn?.addEventListener("click",()=>{
        addEducationBtn.disabled=true
        educationDialog.showModal()
})


let editingEducation=null
const educationDialogTitle=document.getElementById("education-dialog-title")
educationList?.addEventListener("click",(event)=>{
        const button=event.target.closest("[data-action]")
        if(!button) return
        const educationId=Number(button.dataset.educationId)
        const education=currentData.education.find((edu)=>edu.educationId===educationId)
        
        if(button.dataset.action==="edit"){
           
               editingEducation=educationId
               insitutionNameInput.value=education.institutionName ?? ""
               degreeTypeInput.value=education.degreeType ?? ""
               fieldOfStudyInput.value=education.fieldOfStudy ?? ""
               educationStartDateInput.value=education.startDate ?? null
               educationEndDateInput.value=education.endDate ?? ""
               educationDialogTitle.textContent="Edit Education"
               refreshSaveEducationBtn()
               educationDialog.showModal()
        }else if(button.dataset.action==="delete"){
              
               openDeleteDialog(
                      {
                           title:"Delete Education?",
                           message:`Remove "${education.degreeType} in ${education.fieldOfStudy}" at ${education.institutionName}`,
                           onConfirm: async ()=>{
                                    await api.delete(`/users/me/educations/${educationId}`,{auth:true})
                                    currentData.education=currentData.education.filter((edu)=>Number(edu.educationId)!==educationId)
                                    //the list holding this experience
                                    const li=button.closest("li.entry") 
                                    li.remove()
                                    emptyEducation.hidden=currentData.education.length!==0
                           }
                      }
               )
        }
      
})

educationForm?.addEventListener("submit",async (event)=>{
         event.preventDefault()
         saveEducationBtn.disabled=true
         const formData=new FormData(educationForm)
         const payload={
                 institutionName:(formData.get("school").trim() || ""),
                 degreeType:(formData.get("degree").trim() || ""),
                 fieldOfStudy:(formData.get("fieldOfStudy").trim() || ""),
                 startDate:(formData.get("startDate") || null),
                 endDate:(formData.get("endDate") ||null)
         }

             try{

                 if(editingEducation){
                      
                      await api.put(`/users/me/educations/${editingEducation}`,
                        payload,
                        {auth:true}
                      )
               currentData.education=currentData.education.map((item)=>item.educationId===editingEducation?{...item,...payload}:item)
                  const oldCard=educationList?.querySelector(`[data-education-id="${editingEducation}"]`)
                  oldCard.replaceWith(createEducationCard({educationId:editingEducation,...payload}))
                 }else{
                     const data=await api.post("/users/me/educations",payload,{auth:true})
                     currentData={
                               ...currentData,
                               education:[
                                        ...(currentData.education || []),
                                        data
                               ]
                     }
                     
                     educationList.prepend(
                              createEducationCard(data) 
                     )
                    
                     emptyEducation.hidden=true
                 }
                   educationDialog.close()
             }catch(error){
                 
                   setFormMessage(educationError,error.message,"error")
             }finally{
                  saveEducationBtn.disabled=false
                 refreshSaveEducationBtn()
             }

})

educationDialog?.addEventListener("close",()=>{
        editingEducation=null;
        addEducationBtn.disabled=false
         educationForm.reset()
        educationError.textContent=""
})

educationDialog?.querySelector("[data-close]")?.addEventListener("click",()=>{
      educationDialog.close()
})

 function createEducationCard(education){
       
       const li=createEntryCard({
              icon:"🎓",
              title:education.institutionName,
              meta:[education.degreeType,education.fieldOfStudy]
                   .filter(Boolean).join(", "),
              startDate:education.startDate,
              endDate:education.endDate,
              isCurrent:education.isCurrent,
              ariaSubject: `${education.degreeType || education.fieldOfStudy} at ${education.institutionName}`,
              showExpected:true
       })
    li.dataset.educationId = education.educationId;
    li.querySelectorAll("button").forEach(btn => btn.dataset.educationId = education.educationId);
    return li
 }

//account,experience and education deletion and logout
deleteBtn?.addEventListener("click",()=>{
      openDeleteDialog({
            title:null,
            message:null,
            onConfirm:async ()=>{
                    await api.delete("/users/me",{auth:true})
                    clearToken()
                    window.location.href="../auth/index.html"
            }
      })
})
cancelDeleteBtn?.addEventListener("click",()=>deleteDialog.close())

logoutBtn?.addEventListener("click",()=>{
        clearToken()
       window.location.href="../auth/index.html"
})
let onConfirmDelete=null
const deleteTitle=document.getElementById("delete-title")
const deleteMessage=document.getElementById("delete-body")
function openDeleteDialog({title,message,onConfirm}){
     onConfirmDelete=onConfirm
     deleteTitle.textContent=title ?? "Delete your account?"
     deleteMessage.textContent=message ?? "All your data will be removed. This action cannot be undone."
     deleteDialogError.textContent=""
     deleteDialog.showModal()
}

deleteDialog?.addEventListener("close",()=>{
       onConfirmDelete=null
})

confirmDeleteBtn?.addEventListener("click",async ()=>{
       if(!onConfirmDelete) return
       confirmDeleteBtn.disabled=true
       try{
            await onConfirmDelete()
            deleteDialog.close()
       }catch(error){
          setFormMessage(deleteDialogError,error.message,"error")
       }finally{
          confirmDeleteBtn.disabled=false
       }
})

//create education and experience card helper
 function createEntryCard({icon,title,meta,startDate,endDate,isCurrent,ariaSubject,showExpected=false}){
       //the main list 
       const li=document.createElement("li")
       li.className="entry"
      //entry icon div
       const iconDiv=document.createElement("div")
       iconDiv.className="entry-icon"
       iconDiv.textContent=icon
       iconDiv.setAttribute("aria-hidden","true")
       //entry body div
       const bodyDiv=document.createElement("div")
       bodyDiv.className="entry-body"
       //job title
       const titleEl=document.createElement("h3")
       titleEl.className="entry-title"
       titleEl.textContent=title
       //job meta(company and location)
       const metaEl=document.createElement("p")
       metaEl.className="entry-meta"
       metaEl.textContent=meta
       //experience period
       const periodEl=document.createElement("p")
       periodEl.className="entry-dates"
       const start=formatMonthYear(startDate)
       let end;
       const today=new Date().toLocaleDateString("en-CA")
       if(isCurrent || !endDate){
          end="Present"
       }else if(showExpected && endDate>today){
             end=`Expected ${formatMonthYear(endDate)}`
       }else{
            end=formatMonthYear(endDate)
       }
       
       periodEl.textContent=`${start}-${end}`
       //actions(edit and delete buttons)
       const actionsDiv=document.createElement("div")
       actionsDiv.className="entry-actions"
       //edit button
       const editBtn=document.createElement("button")
       editBtn.className="btn"
       editBtn.classList.add("btn-ghost")
       editBtn.setAttribute("data-action","edit")
       editBtn.setAttribute("aria-label",`Edit ${ariaSubject}`)
       editBtn.textContent="Edit"
       //delete button
       const deleteEntryBtn=document.createElement("button")
       deleteEntryBtn.className="btn"
       deleteEntryBtn.classList.add("btn-ghost")
       deleteEntryBtn.setAttribute("data-action","delete")
       deleteEntryBtn.textContent="Delete"
       deleteEntryBtn.setAttribute("aria-label",`Delete ${ariaSubject}`)
        
       bodyDiv.append(titleEl,metaEl,periodEl)
       actionsDiv.append(editBtn,deleteEntryBtn)
       li.append(iconDiv,bodyDiv,actionsDiv)
       return li
 }

const profilePage=document.getElementById("profile-page")
const pageMessage=document.getElementById("profile-message")
function showFullProfileMessage(title,subtitle,retryFn=null){
          profilePage.classList.add("has-page-message")
          showPageMessage(title,subtitle,pageMessage,null,retryFn)
 }

 function hideFullPageMessage(){
         profilePage.classList.remove("has-page-message")
         hidePageMessage(pageMessage)
 }

//initail loading

async function init(){

     const viewedId=new URLSearchParams(window.location.search).get("id")
     const isVisitor=viewedId !==null
     const navAvatar=document.getElementById("nav-profile-link")
    
     
     const path=isVisitor?
              `/users/${encodeURIComponent(viewedId)}/profile`
              :"/users/me/profile"

     pageMessage.textContent="Loading profile..."
     pageMessage.hidden=false
     try{
          const data=await api.get(path)
           document.getElementById("profile-page").classList.toggle("is-visitor",isVisitor && !data.ownProfile)
          navAvatar.classList.toggle("hidden",data.ownProfile)
          currentData=buildState(data)
          renderUserCard(currentData.user)
          renderProfileCard(currentData.profile)
          renderSkillsCard(currentData.skills)
          renderUserExperiences(currentData.experience)
          renderUserEducation(currentData.education)
          hideFullPageMessage()
     }catch(error){
         showFullProfileMessage("An error occurred",error.message,init)
     }
     
}

init()


