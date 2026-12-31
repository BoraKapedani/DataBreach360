(() => {
  let accessToken = null;
  let currentUser = null;
  let checksThisSession = 0;
  const $ = (id) => document.getElementById(id);
  const apiBase = () => $("api-base").value.trim().replace(/\/+$/, "");
  const incidentId = () => {
    const value = Number($("incident-id").value);
    if (!Number.isSafeInteger(value) || value < 1) throw new Error("Enter a valid incident ID.");
    return value;
  };
  const message = (id, text, kind = "") => {
    const el = $(id); el.textContent = text; el.className = "inline-message" + (kind ? " " + kind : "");
  };
  const request = async (path, options = {}) => {
    if (!accessToken) throw new Error("Sign in before using this feature.");
    const headers = new Headers(options.headers || {});
    headers.set("Authorization", "Bearer " + accessToken);
    if (options.body && !(options.body instanceof FormData)) headers.set("Content-Type", "application/json");
    const response = await fetch(apiBase() + path, {...options, headers});
    if (response.status === 204) return null;
    const raw = await response.text();
    let data = null;
    try { data = raw ? JSON.parse(raw) : null; } catch { data = raw; }
    if (!response.ok) {
      const detail = data && typeof data === "object" ? (data.message || data.error || data.detail) : null;
      throw new Error(detail || "Request failed (" + response.status + ").");
    }
    return data;
  };
  const fmtBytes = (bytes) => {
    if (bytes < 1024) return bytes + " B";
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + " KB";
    return (bytes / (1024 * 1024)).toFixed(2) + " MB";
  };
  const shortHash = (hash) => hash ? hash.slice(0, 12) + "…" + hash.slice(-8) : "—";
  const safeDate = (value) => value ? new Date(value).toLocaleString() : "—";
  const setSession = (user) => {
    currentUser = user;
    $("profile-name").textContent = user.fullName || user.email || "Authenticated user";
    $("profile-role").textContent = (user.roles || []).join(", ") || "Authenticated";
    $("profile-avatar").textContent = ($("profile-name").textContent.match(/\b\w/g) || ["U"]).slice(0,2).join("").toUpperCase();
    $("top-avatar").textContent = $("profile-avatar").textContent;
    $("connection-status").textContent = "Authenticated";
    $("metric-session").textContent = "Online";
    $("logout-button").hidden = false;
  };
  const clearSession = () => {
    accessToken = null; currentUser = null;
    $("profile-name").textContent = "Not signed in";
    $("profile-role").textContent = "Authentication required";
    $("profile-avatar").textContent = "—"; $("top-avatar").textContent = "—";
    $("connection-status").textContent = "Not connected";
    $("metric-session").textContent = "Offline";
    $("logout-button").hidden = true;
    $("metric-incidents").textContent = "—"; $("metric-evidence").textContent = "—";
    $("evidence-list").innerHTML = '<tr><td colspan="5" class="table-empty">Sign in and select an incident to load evidence.</td></tr>';
    $("custody-panel").hidden = true;
    message("auth-message", "Session cleared.");
  };
  const loadEvidence = async () => {
    const id = incidentId();
    const rows = await request("/api/v1/incidents/" + id + "/evidence");
    $("metric-evidence").textContent = rows.length;
    const tbody = $("evidence-list"); tbody.replaceChildren();
    if (!rows.length) {
      const tr = document.createElement("tr"), td = document.createElement("td");
      td.colSpan = 5; td.className = "table-empty"; td.textContent = "No evidence has been recorded for this incident.";
      tr.append(td); tbody.append(tr); return;
    }
    rows.forEach((item) => {
      const tr = document.createElement("tr");
      const name = document.createElement("td"); name.innerHTML = '<span class="file-type">FILE</span>';
      const fileName = document.createElement("b"); fileName.className = "evidence-name"; fileName.textContent = item.fileName;
      name.append(fileName);
      const size = document.createElement("td"); size.textContent = fmtBytes(item.fileSizeBytes);
      const hash = document.createElement("td"); hash.className = "hash-cell"; hash.textContent = shortHash(item.sha256); hash.title = item.sha256;
      const date = document.createElement("td"); date.textContent = safeDate(item.recordedAt);
      const actions = document.createElement("td"); actions.className = "action-cell";
      const verify = document.createElement("button"); verify.className = "table-action"; verify.textContent = "Verify";
      verify.addEventListener("click", async () => {
        verify.disabled = true; verify.textContent = "Checking…";
        try {
          const result = await request("/api/v1/evidence/" + item.id + "/verify", {method:"POST"});
          checksThisSession++; $("metric-checks").textContent = checksThisSession;
          message("evidence-message", result.integrityValid ? "Integrity verified: SHA-256 matches the stored evidence." : "WARNING: SHA-256 mismatch. Preserve this record and investigate.", result.integrityValid ? "success" : "error");
        } catch (error) { message("evidence-message", error.message, "error"); }
        finally { verify.disabled = false; verify.textContent = "Verify"; }
      });
      const download = document.createElement("button"); download.className = "table-action subtle"; download.textContent = "Download";
      download.addEventListener("click", async () => {
        download.disabled = true; download.textContent = "Preparing…";
        try {
          const response = await fetch(apiBase() + "/api/v1/evidence/" + item.id + "/download", {
            headers: {Authorization: "Bearer " + accessToken}
          });
          if (!response.ok) {
            const detail = await response.text();
            throw new Error(detail || "Download failed (" + response.status + ").");
          }
          const blob = await response.blob();
          const url = URL.createObjectURL(blob);
          const anchor = document.createElement("a");
          anchor.href = url; anchor.download = item.fileName || ("evidence-" + item.id);
          document.body.append(anchor); anchor.click(); anchor.remove();
          URL.revokeObjectURL(url);
          message("evidence-message", "Evidence download started.", "success");
        } catch (error) { message("evidence-message", error.message, "error"); }
        finally { download.disabled = false; download.textContent = "Download"; }
      });
      const custody = document.createElement("button"); custody.className = "table-action subtle"; custody.textContent = "Custody";
      custody.addEventListener("click", () => showCustody(item));
      actions.append(verify, download, custody); tr.append(name,size,hash,date,actions); tbody.append(tr);
    });
  };
  const showCustody = async (item) => {
    try {
      const events = await request("/api/v1/evidence/" + item.id + "/custody");
      $("custody-caption").textContent = item.fileName + " · " + events.length + " events";
      const list = $("custody-list"); list.replaceChildren();
      if (!events.length) {
        const p = document.createElement("p"); p.className = "table-empty"; p.textContent = "No custody events found."; list.append(p);
      }
      events.forEach((event) => {
        const row = document.createElement("div"); row.className = "custody-event";
        const marker = document.createElement("span"); marker.className = "custody-marker";
        const body = document.createElement("div");
        const title = document.createElement("b"); title.textContent = event.eventType.replaceAll("_"," ");
        const detail = document.createElement("p"); detail.textContent = event.details || "No additional details.";
        const time = document.createElement("small"); time.textContent = "User #" + event.actorUserId + " · " + safeDate(event.occurredAt);
        body.append(title,detail,time); row.append(marker,body); list.append(row);
      });
      $("custody-panel").hidden = false;
    } catch (error) { message("evidence-message", error.message, "error"); }
  };
  $("login-form").addEventListener("submit", async (event) => {
    event.preventDefault();
    const button = $("login-submit"); button.disabled = true; button.textContent = "Signing in…";
    try {
      const response = await fetch(apiBase() + "/api/v1/auth/login", {
        method:"POST", headers:{"Content-Type":"application/json"},
        body:JSON.stringify({email:$("login-email").value.trim(),password:$("login-password").value})
      });
      const data = await response.json().catch(() => ({}));
      if (!response.ok) throw new Error(data.message || data.detail || "Sign-in failed (" + response.status + ").");
      accessToken = data.accessToken;
      if (!accessToken) throw new Error("The login response did not include an access token.");
      setSession({fullName:data.fullName,email:data.email,roles:data.roles || []});
      $("login-password").value = "";
      message("auth-message", "Signed in successfully. Token remains in page memory.", "success");
      try {
        const me = await request("/api/v1/auth/me");
        currentUser = {...currentUser,...me};
        $("profile-name").textContent = me.fullName || me.email || currentUser.fullName;
        $("profile-role").textContent = (me.authorities || []).filter(a => a.startsWith("ROLE_")).map(a => a.slice(5)).join(", ") || "Authenticated";
      } catch (_) {}
      try {
        const incidents = await request("/api/v1/incidents?page=0&size=100");
        $("metric-incidents").textContent = Array.isArray(incidents) ? incidents.length : (incidents.totalElements ?? (incidents.content || []).length);
      } catch (_) {}
    } catch (error) {
      accessToken = null; message("auth-message", error.message, "error");
    } finally { button.disabled = false; button.textContent = "Sign in"; }
  });
  $("load-evidence").addEventListener("click", async () => {
    try { await loadEvidence(); message("evidence-message", "Evidence list loaded.", "success"); }
    catch (error) { message("evidence-message", error.message, "error"); }
  });
  $("upload-form").addEventListener("submit", async (event) => {
    event.preventDefault();
    const file = $("evidence-file").files[0]; if (!file) return;
    const button = $("upload-button"); button.disabled = true; button.textContent = "Uploading…";
    try {
      const id = incidentId(); const form = new FormData(); form.append("file", file);
      await request("/api/v1/incidents/" + id + "/evidence", {method:"POST",body:form});
      $("evidence-file").value = ""; await loadEvidence();
      message("evidence-message", "Evidence uploaded and recorded in the chain of custody.", "success");
    } catch (error) { message("evidence-message", error.message, "error"); }
    finally { button.disabled = false; button.textContent = "Upload evidence"; }
  });
  $("logout-button").addEventListener("click", clearSession);
  $("close-custody").addEventListener("click", () => $("custody-panel").hidden = true);
  document.querySelectorAll(".nav-item").forEach((link) => link.addEventListener("click", () => {
    document.querySelectorAll(".nav-item").forEach((item) => item.classList.remove("active"));
    link.classList.add("active");
  }));

  const taskIncident = () => {
    const id = Number($("task-incident-id").value || $("incident-id").value);
    if (!Number.isSafeInteger(id) || id < 1) throw new Error("Enter a valid incident ID.");
    return id;
  };
  const loadTasks = async () => {
    const tasks = await request("/api/v1/incidents/" + taskIncident() + "/tasks");
    const list = $("task-list"); list.replaceChildren();
    if (!tasks.length) { const empty=document.createElement("div"); empty.className="task-empty"; empty.textContent="No response tasks for this incident."; list.append(empty); return; }
    tasks.forEach(task => {
      const card=document.createElement("article"); card.className="task-card";
      const main=document.createElement("div"); main.className="task-card-main";
      const heading=document.createElement("div"); heading.className="task-card-heading";
      const title=document.createElement("b"); title.textContent=task.title;
      const status=document.createElement("span"); status.className="task-status"; status.textContent=task.status.replaceAll("_"," ");
      heading.append(title,status);
      const desc=document.createElement("p"); desc.textContent=task.description || "No description.";
      const meta=document.createElement("small"); meta.textContent="Task #"+task.id+" · Assignee: "+(task.assignedToUserId ?? "Unassigned")+" · Due: "+safeDate(task.dueAt);
      main.append(heading,desc,meta);
      const controls=document.createElement("div"); controls.className="task-controls";
      const select=document.createElement("select"); select.setAttribute("aria-label","Task status");
      ["OPEN","IN_PROGRESS","BLOCKED","COMPLETED","CANCELLED"].forEach(value=>{const opt=document.createElement("option");opt.value=value;opt.textContent=value.replaceAll("_"," ");select.append(opt);});
      select.value=task.status;
      const save=document.createElement("button"); save.type="button";save.className="table-action";save.textContent="Update";
      save.addEventListener("click",async()=>{save.disabled=true;try{
        await request("/api/v1/tasks/"+task.id,{method:"PATCH",body:JSON.stringify({title:task.title,description:task.description,status:select.value,assignedToUserId:task.assignedToUserId,dueAt:task.dueAt})});
        message("task-message","Task updated.","success");await loadTasks();
      }catch(error){message("task-message",error.message,"error");}finally{save.disabled=false;}});
      const comments=document.createElement("button");comments.type="button";comments.className="table-action subtle";comments.textContent="Comments";
      comments.addEventListener("click",async()=>{try{
        const rows=await request("/api/v1/tasks/"+task.id+"/comments");
        const history=rows.map(c=>"User #"+c.authorUserId+" · "+safeDate(c.createdAt)+"\n"+c.body).join("\n\n")||"No comments yet.";
        window.alert(history);
        const body=window.prompt("Add a comment to this task:");
        if(body && body.trim()){await request("/api/v1/tasks/"+task.id+"/comments",{method:"POST",body:JSON.stringify({body:body.trim()})});message("task-message","Comment added.","success");}
      }catch(error){message("task-message",error.message,"error");}});
      controls.append(select,save,comments);card.append(main,controls);list.append(card);
    });
  };
  $("load-tasks").addEventListener("click",async()=>{try{await loadTasks();message("task-message","Tasks loaded.","success");}catch(error){message("task-message",error.message,"error");}});
  $("task-form").addEventListener("submit",async event=>{
    event.preventDefault();const button=$("create-task");button.disabled=true;
    try{
      const due=$("task-due").value;
      const payload={title:$("task-title").value.trim(),description:$("task-description").value.trim()||null,assignedToUserId:$("task-assignee").value?Number($("task-assignee").value):null,dueAt:due?new Date(due).toISOString():null};
      await request("/api/v1/incidents/"+taskIncident()+"/tasks",{method:"POST",body:JSON.stringify(payload)});
      $("task-title").value="";$("task-description").value="";$("task-assignee").value="";$("task-due").value="";
      await loadTasks();message("task-message","Task created.","success");
    }catch(error){message("task-message",error.message,"error");}finally{button.disabled=false;}
  });
  $("metric-checks").textContent = "0";
})();