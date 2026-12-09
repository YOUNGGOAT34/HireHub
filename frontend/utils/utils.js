
export function formatEnum(value){
     if(!value){
         return ""
     }
     const text =String(value).toLowerCase().replace(/_/g," ")
     return text.charAt(0).toUpperCase()+text.slice(1)
}
function formatDate(isoString){
     return isoString? new Date(isoString).toLocaleDateString():""
}
function formatSalary(salary){
       if(!salary){
         return ""
       }
      
       const formattedSalary=new Intl.NumberFormat("en-KE",{
             style:"currency",
             currency:"KES",
       }).format(salary)
     
     return formattedSalary
}
function createBadge(text){
     const badge=document.createElement("span")
     badge.className="badge"
     badge.textContent=text
     return badge
}
function createBadges(job){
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
function getInitial(name){
     const trimmed=(name || "").trim();
     return trimmed ? Array.from(trimmed)[0].toUpperCase():"?"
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

function createAvatar(name,extraClass){
      const avatar=document.createElement("div")
      avatar.className="avatar"+(extraClass? " "+extraClass: "")
      avatar.textContent=getInitial(name)
      avatar.style.backgroundColor=colorFromName(name)
      avatar.setAttribute("aria-hidden","true")
      return avatar
}

//helpers
export function setFormMessage(element,text,type){
      element.textContent=text
      element.className="form-message "+type
}
export function setLoading(button,isLoading,text){
      button.disabled=isLoading;
      button.textContent=text;
}
