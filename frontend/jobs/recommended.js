
import { getToken,api } from "../utils/api.js"
import { setStatus,showPageMessage,hidePageMessage,createJobCard } from "../utils/utils.js"


(()=>{
     
      if(!getToken()){
          window.location.href="../auth/index.html?redirect=../jobs/recommended.html"
          return
      } 

      let nextPage=0
      let PAGE_SIZE=10
      const pageMessage=document.getElementById("recommended-message")
      const loadMoreBtn=document.getElementById("load-more-btn")
      //variables
      const jobList=document.getElementById("job-list")
     
function createRecommendedJobCard(job) {
            //base card
            const card = createJobCard(job);
            const info = card.querySelector(".job-info");
            const title = info.querySelector(".job-title");
            
            // Wrap the existing title with a header row + match score badge
            const header = document.createElement("div");
            header.className = "job-card-header";
            
            const scoreBadge = document.createElement("span");
            scoreBadge.className = "match-score";
            scoreBadge.textContent = `${job.scorePercentage ?? 0}% match`;
            title.replaceWith(header);
            header.append(title, scoreBadge);

            // 3. Append matching & missing skills breakdown at the bottom of .job-info
            if (job.matching || job.missing) {
                const breakdown = document.createElement("div");
                breakdown.className = "skill-breakdown";

                if (job.matching) {
                    breakdown.appendChild(createSkillRow("Matching skills:", job.matching, "skill-label-match"));
                }
                if (job.missing) {
                    breakdown.appendChild(createSkillRow("Missing skills:", job.missing, "skill-label-missing"));
                }

                info.appendChild(breakdown);
            }

            return card;
        }

        function createSkillRow(labelText, skillsText, labelClass) {
            const row = document.createElement("div");
            row.className = "skill-row";

            const label = document.createElement("span");
            label.className = labelClass;
            label.textContent = labelText;

            const text = document.createElement("span");
            text.className = "skill-list-text";
            text.textContent = skillsText;

            row.append(label, text);
            return row;
        }


      async function getRecommendedJobs(){
             setStatus(jobList.children.length===0?"Loading jobs...":"")
             loadMoreBtn.disabled=true
             loadMoreBtn.textContent="Loading..."
             try{
                 const data=await api.get(`/users/me/feed?page=${nextPage}&size=${PAGE_SIZE}`)
                 const jobs=data.content || []
                 if(nextPage===0 && jobs.length===0){
                      setStatus("")
                      showPageMessage(
                            "No matching jobs right now",
                            "We couldn't find open roles matching your current profile skills. Try adding more skills to your profile or browse all available jobs",
                             pageMessage,
                             loadMoreBtn,
                             ()=>{
            
                                  window.location.href="../profile/profile.html"
                             },
                             "Add skills"
                      )
                      return
                 }
                  setStatus("")
                 hidePageMessage(pageMessage)
                 jobs.forEach((job)=>{
                     jobList.append(createRecommendedJobCard(job))
                 })
                 
                 nextPage=data.number+1
                 loadMoreBtn.textContent="Load more"  
                 loadMoreBtn.hidden=data.last
                 loadMoreBtn.disabled=data.last
             }catch(error){
                showPageMessage("Could not load recommended jobs",error.message,pageMessage,loadMoreBtn,getRecommendedJobs)
             }finally{
                  setStatus("")
                  loadMoreBtn.disabled=false
                  loadMoreBtn.textContent="Load more"
             }
      }
      getRecommendedJobs()

      loadMoreBtn.addEventListener("click",getRecommendedJobs)
})()