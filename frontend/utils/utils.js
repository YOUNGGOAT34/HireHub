

export const STATUS_LABELS={
    ACTIVELY_LOOKING:"Actively looking",
    OPEN_TO_OFFERS:"Open to offers",
    NOT_LOOKING:"Not looking"
}

export const INDUSTRY_LABELS={
         FINTECH:"Fintech",
          HEALTHTECH:"Healthtech",
          EDTECH:"Edtech",
          ECOMMERCE:"Ecommerce",
          SAAS_CLOUD:"Saas cloud",
          AI_DATA:"AI Data",
          CYBERSECURITY:"Cybersecurity",
          TELECOM:"Telecom",
          LOGISTICS:"Logistics",
          MEDIA_ENTERTAINMENT:"Media Entertainment",
          CONSULTING:"Consulting",
          OTHER:"Other"
}

function createBadge(text){
     const badge=document.createElement("span")
     badge.className="badge"
     badge.textContent=text
     return badge
}


//job card
export function jobLoadingTemplate(){
      const template=document.createElement("template")
      template.innerHTML=`
            <li class="job-card is-skeleton" aria-hidden="true">
                <div class="job-info">
                <div class="skeleton-line w-60"></div>
                <div class="skeleton-line w-40"></div>
                <div class="skeleton-line w-80"></div>
                </div>
            </li>
        `
     return template.content.firstElementChild.cloneNode(true)
}
function jobCardTemplate(){
       const template=document.createElement("template")
       template.innerHTML=`
          <li class="job-card">
          <div class="job-card-body">
               <span class="job-avatar-slot"></span>
               <div class="job-info">
               <div class="job-card-header">
                    <h2 class="job-title"><a class="job-link"></a></h2>
               </div>
               <p class="job-company"></p>
               <p class="job-meta job-location"></p>
               <p class="job-meta job-posted"></p>
               <span class="job-badges-slot"></span>
               <div class="job-extras"></div>
               </div>
          </div>
          </li>
       `
       return template.content.firstElementChild.cloneNode(true)
}
export function createJobCard(job,showCompany=true) {

  const card =jobCardTemplate()
   card.querySelector(".job-avatar-slot").replaceWith(createAvatar(job.companyName))
   const link = card.querySelector(".job-link")
   showCompany?link.href = "job.html?id=" + encodeURIComponent(job.id) :link.href="../jobs/job.html?id="+encodeURIComponent(job.id)
   link.textContent = job.title
  
   //the company that posted the job
   if(showCompany && job.companyName){
        const company = card.querySelector(".job-company")
        company.textContent = job.companyName
   }
   //location
   const location = job.location
   const locationTag = card.querySelector(".job-location")
   locationTag.textContent = location
   //job metadata
   const meta = card.querySelector(".job-posted")
   const posted = job.createdAt ? new Date(job.createdAt).toLocaleDateString() : ""
   meta.textContent = [
      "Posted " + posted + ""
   ].filter(Boolean).join(" . ")
   card.querySelector(".job-badges-slot").replaceWith(createBadges(job))
   return card
}

function colorFromName(name){
      if(!name){
           return "#6b7280"
      }

      let hash=0
      for(let i=0;i<name.length;i++){
           hash=name.charCodeAt(i)+((hash<<5)-hash)
      }
      const hue=Math.abs(hash)%360
      return "hsl("+hue+",55%,38%)"
}

function getInitial(name){
     const trimmed=(name || "").trim();
     return trimmed ? Array.from(trimmed)[0].toUpperCase():"?"
}
export function createAvatar(name,extraClass){
      const avatar=document.createElement("div")
      avatar.className="avatar"+(extraClass? " "+extraClass: "")
      avatar.textContent=getInitial(name)
      avatar.style.backgroundColor=colorFromName(name)
      avatar.setAttribute("aria-hidden","true")
      return avatar
}

export function formatSalary(salary){
       if(!salary){
         return ""
       }
      
       const formattedSalary=new Intl.NumberFormat("en-KE",{
             style:"currency",
             currency:"KES",
       }).format(salary)
     
     return formattedSalary
}

export function formatDate(isoString){
     return isoString? new Date(isoString).toLocaleDateString():""
}

export function formatMonthYear(isoString) {
  if (!isoString) return "";
  const date = new Date(isoString.includes("T") ? isoString : `${isoString}T00:00:00`);

  return date.toLocaleDateString("en-US", {
    month: "short",
    year: "numeric",
  });
}

export function formatEnum(value){
     if(!value){
         return ""
     }
     const text =String(value).toLowerCase().replace(/_/g," ")
     return text.charAt(0).toUpperCase()+text.slice(1)
}

export function setStatus(text) {
    const statusEl=document.getElementById("job-status")
    statusEl.textContent=text
}

export function createBadges(job){
     const wrapper=document.createElement("div")
     wrapper.className="badges";

     [
         formatEnum(job.workPlaceType),
         formatEnum(job.employmentType),
         formatEnum(job.experienceLevel),
         formatSalary(job.salary)
     ].filter(Boolean)
      .forEach(function(text){
           
            wrapper?.appendChild(createBadge(text))
      })
      return wrapper
}
//helpers
 export function showPageMessage(title,text,pageMessage,loadMore,onRetry,btnText){
            if(loadMore){
                 loadMore.hidden=true
            }
            const heading=document.createElement("h2")
            heading.textContent=title

            const paragraph=document.createElement("p")
            paragraph.textContent=text

            const nodes=[heading,paragraph]
        
            if(onRetry){
                 const button=document.createElement("button")
                 button.type="button"
                 button.className="btn btn-secondary"
                 
                 btnText?button.textContent=btnText:button.textContent="Try again"
               
                 button.addEventListener("click",()=>{
                       hidePageMessage(pageMessage)
                       onRetry()
                 })
                 nodes.push(button)
            }
           
            pageMessage.replaceChildren(...nodes)
            pageMessage.hidden=false
            
          
    }

export function hidePageMessage(pageMessage){
         pageMessage.hidden=true
         pageMessage.replaceChildren()
    }

export function setFormMessage(element,text,type){
      element.textContent=text
      element.className="form-message "+type
}
export function setLoading(button,isLoading,text){
      button.disabled=isLoading;
      button.textContent=text;
}
export function isValidEmail(email) {
     const pattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
     return pattern.test(email)
}
export function validateName(input, message,silent=false) {
     if (input?.value.trim().length < 2) {
          if(!silent) showError(input, message + " is required")
          return false
     }
     hideError(input)
     return true
}
export function validateEmail(input,silent=false) {
     if (!isValidEmail(input?.value.trim())) {
          if(!silent) showError(input, "please enter a valid email address")
          return false
     }
     hideError(input)
     return true
}

export function setupFormValidation(form,submitButton,fields) {
      if(!form || !submitButton) return ()=>{}
      const updateBtnState=()=>{
           const allValid=fields.every(({input,validate})=>validate(input,true))  
           submitButton.disabled=!allValid   
      }
     
      fields.forEach(({input,validate})=>{
            clearError(input)
            input?.addEventListener("blur",function(){
                 validate(input,false)
            })
            input?.addEventListener("input",function(){
                  if(input.classList.contains("invalid")){
                     validate(input,false)
                  }
                  updateBtnState()
                 })

      })
    updateBtnState()
    return updateBtnState;
}

export function showError(input, message){
     const formGroup = input?.closest(".form-group, .field")
     const errorEl = formGroup?.querySelector(".error-message") ?? formGroup?.querySelector(".field-error")
     errorEl.textContent = message
     
     input?.classList.add("invalid");
}

export function clearError(input) {
     input.addEventListener("focus", function () {
           hideError(input)
     })
}
export function hideError(input){
       const formGroup=input?.closest(".form-group,.field")
       const errorEl=formGroup?.querySelector(".error-message") ?? formGroup.querySelector(".field-error")
       if(errorEl) errorEl.textContent=""
       input?.classList.remove("invalid")
}

export function updateBtnState(btn){
       if(!btn){
           return
       }
       const emailOk=validateEmail(loginEmail)
       const passwordOk=validateLoginPassword(loginPassword)
       btn.disabled=!(emailOk && passwordOk)
}