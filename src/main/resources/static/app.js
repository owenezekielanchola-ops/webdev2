const API_BASE = "";

let csrfState = null;
let currentUser = { authenticated: false, username: null, role: null };

let ownersCache = [];
let editingOwner = null;
let petPage = 0;
const petPageSize = 5;
let petTotalPages = 1;
let editingPet = null;

async function refreshCsrf() {
  const res = await fetch(`${API_BASE}/api/auth/csrf`, { credentials: "same-origin" });
  if (!res.ok) {
    throw new Error(`Could not load CSRF token (${res.status})`);
  }
  csrfState = await res.json();
  return csrfState;
}

async function request(path, options = {}) {
  const method = (options.method || "GET").toUpperCase();
  const headers = { ...(options.headers || {}) };

  if (["POST", "PUT", "PATCH", "DELETE"].includes(method)) {
    const csrf = csrfState || (await refreshCsrf());
    headers[csrf.headerName] = csrf.token;
  }

  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    method,
    headers,
    credentials: "same-origin"
  });

  const type = response.headers.get("content-type") || "";
  const body = response.status === 204
    ? null
    : type.includes("application/json")
      ? await response.json()
      : await response.text();

  if (!response.ok) {
    if (response.status === 401 && path !== "/api/auth/login") {
      applyAuthState({ authenticated: false, username: null, role: null }, "Session expired or not signed in. Please sign in.");
    }
    const message = typeof body === "object" && body !== null && body.message
      ? body.message
      : `Request failed (${response.status})`;
    const error = new Error(message);
    error.status = response.status;
    error.details = body;
    throw error;
  }
  return body;
}

function setFeedback(msgEl, listEl, text, kind = "", fieldErrors = null) {
  msgEl.className = kind ? `status ${kind}` : "status";
  msgEl.textContent = text;
  if (listEl) {
    listEl.replaceChildren();
    if (Array.isArray(fieldErrors)) {
      for (const fe of fieldErrors) {
        const li = document.createElement("li");
        li.textContent = `${fe.field}: ${fe.message}`;
        listEl.appendChild(li);
      }
    }
  }
}

function isManager() {
  return currentUser.authenticated && currentUser.role === "MANAGER";
}

function ownerNameById(ownerId) {
  const found = ownersCache.find((o) => o.id === ownerId);
  return found ? `${found.fullName} (#${found.id})` : `#${ownerId}`;
}

// ============================================================================
// AUTHENTICATION UI
// ============================================================================
const loggedOutView = document.getElementById("loggedOutView");
const loggedInView = document.getElementById("loggedInView");
const loginForm = document.getElementById("loginForm");
const loginUsername = document.getElementById("loginUsername");
const loginPassword = document.getElementById("loginPassword");
const loginBtn = document.getElementById("loginBtn");
const logoutBtn = document.getElementById("logoutBtn");
const currentUserText = document.getElementById("currentUserText");
const authMsg = document.getElementById("authMsg");
const clinicContent = document.getElementById("clinicContent");
const roleNotice = document.getElementById("roleNotice");

const ownerForm = document.getElementById("ownerForm");
const petForm = document.getElementById("petForm");
const vaccineForm = document.getElementById("vaccineForm");

function applyAuthState(user, customMessage = null, kind = "") {
  currentUser = user;
  if (!user.authenticated) {
    loggedOutView.hidden = false;
    loggedInView.hidden = true;
    clinicContent.hidden = true;
    currentUserText.textContent = "";
    authMsg.className = kind ? `status ${kind}` : "status";
    authMsg.textContent = customMessage || "Please sign in to access Veterinary Clinic records.";
    return;
  }

  loggedOutView.hidden = true;
  loggedInView.hidden = false;
  clinicContent.hidden = false;
  currentUserText.textContent = `Signed in as ${user.username} (Role: ${user.role})`;
  authMsg.className = "status success";
  authMsg.textContent = customMessage || `Active session for ${user.username}.`;

  const manager = isManager();
  ownerForm.hidden = !manager;
  petForm.hidden = !manager;
  vaccineForm.hidden = !manager;
  roleNotice.hidden = manager;
  if (!manager) {
    roleNotice.textContent = "Read-only session (READER): create, update, delete, and vaccine actions require MANAGER role.";
  }
}

async function initSession() {
  try {
    await refreshCsrf();
    const me = await request("/api/auth/me");
    applyAuthState(me);
    if (me.authenticated) {
      await loadAllClinicData();
    }
  } catch (err) {
    applyAuthState({ authenticated: false, username: null, role: null }, `Could not verify session: ${err.message}`, "error");
  }
}

async function loadAllClinicData() {
  await loadOwners();
  await loadPets();
  await loadVaccinesAndRecords();
}

loginForm.addEventListener("submit", async (e) => {
  e.preventDefault();
  const username = loginUsername.value.trim();
  const password = loginPassword.value;
  if (!username || !password) {
    authMsg.className = "status error";
    authMsg.textContent = "Enter both username and password.";
    return;
  }

  loginBtn.disabled = true;
  authMsg.className = "status";
  authMsg.textContent = "Signing in...";
  try {
    await refreshCsrf();
    const me = await request("/api/auth/login", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ username, password })
    });
    loginPassword.value = "";
    await refreshCsrf();
    applyAuthState(me, `Signed in as ${me.username} (${me.role}).`);
    await loadAllClinicData();
  } catch (err) {
    authMsg.className = "status error";
    authMsg.textContent = `Sign-in failed (${err.status || "network"}): ${err.message}`;
  } finally {
    loginBtn.disabled = false;
  }
});

logoutBtn.addEventListener("click", async () => {
  logoutBtn.disabled = true;
  try {
    await request("/api/auth/logout", { method: "POST" });
    await refreshCsrf();
    ownersCache = [];
    resetOwnerForm();
    resetPetForm();
    applyAuthState({ authenticated: false, username: null, role: null }, "Signed out.", "success");
  } catch (err) {
    authMsg.className = "status error";
    authMsg.textContent = `Logout error: ${err.message}`;
  } finally {
    logoutBtn.disabled = false;
  }
});

// ============================================================================
// OWNERS CRUD
// ============================================================================
const ownerFormTitle = document.getElementById("ownerFormTitle");
const ownerFullName = document.getElementById("ownerFullName");
const ownerPhone = document.getElementById("ownerPhone");
const ownerEmail = document.getElementById("ownerEmail");
const ownerSubmitBtn = document.getElementById("ownerSubmitBtn");
const ownerPatchBtn = document.getElementById("ownerPatchBtn");
const ownerCancelBtn = document.getElementById("ownerCancelBtn");
const ownerFormMsg = document.getElementById("ownerFormMsg");
const ownerFieldErrors = document.getElementById("ownerFieldErrors");
const ownersStatus = document.getElementById("ownersStatus");
const ownersBody = document.getElementById("ownersBody");

function resetOwnerForm() {
  editingOwner = null;
  ownerForm.reset();
  ownerFormTitle.textContent = "Add New Owner";
  ownerSubmitBtn.textContent = "Create Owner";
  ownerPatchBtn.hidden = true;
}

function startEditOwner(owner) {
  editingOwner = { ...owner };
  ownerFullName.value = owner.fullName;
  ownerPhone.value = owner.phone;
  ownerEmail.value = owner.email;
  ownerFormTitle.textContent = `Edit Owner #${owner.id}`;
  ownerSubmitBtn.textContent = "Save Full Update (PUT)";
  ownerPatchBtn.hidden = false;
  setFeedback(ownerFormMsg, ownerFieldErrors, `Loaded owner #${owner.id} for editing.`);
}

async function loadOwners() {
  ownersStatus.className = "status";
  ownersStatus.textContent = "Loading owners...";
  try {
    const page = await request("/api/owners?page=0&size=100");
    ownersCache = Array.isArray(page.content) ? page.content : [];
    renderOwners(ownersCache);
    populateOwnerDropdown(ownersCache);
  } catch (err) {
    ownersBody.replaceChildren();
    ownersStatus.className = "status error";
    ownersStatus.textContent = `Could not load owners: ${err.message}`;
  }
}

function renderOwners(owners) {
  ownersBody.replaceChildren();
  if (owners.length === 0) {
    ownersStatus.textContent = "No owners registered yet.";
    return;
  }
  const manager = isManager();
  for (const owner of owners) {
    const tr = document.createElement("tr");
    for (const val of [owner.id, owner.fullName, owner.phone, owner.email]) {
      const td = document.createElement("td");
      td.textContent = String(val);
      tr.appendChild(td);
    }
    const actionTd = document.createElement("td");
    actionTd.className = "row-actions";
    if (manager) {
      const editBtn = document.createElement("button");
      editBtn.type = "button";
      editBtn.textContent = "Edit";
      editBtn.addEventListener("click", () => startEditOwner(owner));

      const delBtn = document.createElement("button");
      delBtn.type = "button";
      delBtn.textContent = "Delete";
      delBtn.addEventListener("click", () => handleDeleteOwner(owner));

      actionTd.append(editBtn, delBtn);
    } else {
      actionTd.textContent = "Read-only";
    }
    tr.appendChild(actionTd);
    ownersBody.appendChild(tr);
  }
  ownersStatus.textContent = `Loaded ${owners.length} owner(s).`;
}

function populateOwnerDropdown(owners) {
  const select = document.getElementById("petOwnerSelect");
  const prev = select.value;
  select.replaceChildren();
  const placeholder = document.createElement("option");
  placeholder.value = "";
  placeholder.textContent = "-- Select Owner --";
  select.appendChild(placeholder);
  for (const o of owners) {
    const opt = document.createElement("option");
    opt.value = String(o.id);
    opt.textContent = `${o.fullName} (${o.email})`;
    select.appendChild(opt);
  }
  if (prev) select.value = prev;
}

async function submitOwner(method) {
  const fullName = ownerFullName.value.trim();
  const phone = ownerPhone.value.trim();
  const email = ownerEmail.value.trim();

  if (method !== "PATCH" && (!fullName || !phone || !email)) {
    setFeedback(ownerFormMsg, ownerFieldErrors, "Please fill in Full Name, Phone, and Email.", "error");
    return;
  }

  let payload;
  if (method === "PATCH" && editingOwner) {
    payload = {};
    if (fullName !== editingOwner.fullName) payload.fullName = fullName;
    if (phone !== editingOwner.phone) payload.phone = phone;
    if (email !== editingOwner.email) payload.email = email;
    if (Object.keys(payload).length === 0) {
      setFeedback(ownerFormMsg, ownerFieldErrors, "No owner fields were changed for PATCH.", "error");
      return;
    }
  } else {
    payload = { fullName, phone, email };
  }

  ownerSubmitBtn.disabled = true;
  ownerPatchBtn.disabled = true;
  setFeedback(ownerFormMsg, ownerFieldErrors, "Saving owner...");
  try {
    const path = editingOwner ? `/api/owners/${editingOwner.id}` : "/api/owners";
    const httpMethod = editingOwner ? method : "POST";
    const saved = await request(path, {
      method: httpMethod,
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });
    const verb = editingOwner ? "updated" : "created";
    resetOwnerForm();
    setFeedback(ownerFormMsg, ownerFieldErrors, `Owner #${saved.id} (${saved.fullName}) ${verb}.`, "success");
    await loadOwners();
    await loadPets();
  } catch (err) {
    setFeedback(
      ownerFormMsg,
      ownerFieldErrors,
      `Error (${err.status || "network"}): ${err.message}`,
      "error",
      err.details && err.details.errors
    );
  } finally {
    ownerSubmitBtn.disabled = false;
    ownerPatchBtn.disabled = false;
  }
}

async function handleDeleteOwner(owner) {
  if (!window.confirm(`Delete owner "${owner.fullName}" (ID #${owner.id})?`)) {
    return;
  }
  try {
    await request(`/api/owners/${owner.id}`, { method: "DELETE" });
    if (editingOwner && editingOwner.id === owner.id) resetOwnerForm();
    setFeedback(ownerFormMsg, ownerFieldErrors, `Owner #${owner.id} (${owner.fullName}) deleted.`, "success");
    await loadOwners();
  } catch (err) {
    setFeedback(ownerFormMsg, ownerFieldErrors, `Delete failed (${err.status || "network"}): ${err.message}`, "error");
  }
}

ownerForm.addEventListener("submit", (e) => {
  e.preventDefault();
  submitOwner(editingOwner ? "PUT" : "POST");
});
ownerPatchBtn.addEventListener("click", () => submitOwner("PATCH"));
ownerCancelBtn.addEventListener("click", () => {
  resetOwnerForm();
  setFeedback(ownerFormMsg, ownerFieldErrors, "Owner form cleared.");
});

// ============================================================================
// PETS CRUD
// ============================================================================
const petFormTitle = document.getElementById("petFormTitle");
const petMicrochip = document.getElementById("petMicrochip");
const petName = document.getElementById("petName");
const petSpecies = document.getElementById("petSpecies");
const petBreed = document.getElementById("petBreed");
const petOwnerSelect = document.getElementById("petOwnerSelect");
const petSubmitBtn = document.getElementById("petSubmitBtn");
const petPatchBtn = document.getElementById("petPatchBtn");
const petCancelBtn = document.getElementById("petCancelBtn");
const petFormMsg = document.getElementById("petFormMsg");
const petFieldErrors = document.getElementById("petFieldErrors");

const speciesFilter = document.getElementById("speciesFilter");
const filterBtn = document.getElementById("filterBtn");
const clearFilterBtn = document.getElementById("clearFilterBtn");
const prevPageBtn = document.getElementById("prevPageBtn");
const nextPageBtn = document.getElementById("nextPageBtn");
const pageLabel = document.getElementById("pageLabel");
const petsStatus = document.getElementById("petsStatus");
const petsBody = document.getElementById("petsBody");

const petIdInput = document.getElementById("petIdInput");
const lookupBtn = document.getElementById("lookupBtn");
const detailStatus = document.getElementById("detailStatus");
const petDetailCard = document.getElementById("petDetailCard");

function resetPetForm() {
  editingPet = null;
  petForm.reset();
  petFormTitle.textContent = "Register New Pet";
  petSubmitBtn.textContent = "Create Pet";
  petPatchBtn.hidden = true;
}

function startEditPet(pet) {
  editingPet = { ...pet };
  petMicrochip.value = pet.microchipNumber;
  petName.value = pet.name;
  petSpecies.value = pet.species;
  petBreed.value = pet.breed || "";
  petOwnerSelect.value = pet.ownerId != null ? String(pet.ownerId) : "";
  petFormTitle.textContent = `Edit Pet #${pet.id}`;
  petSubmitBtn.textContent = "Save Full Update (PUT)";
  petPatchBtn.hidden = false;
  setFeedback(petFormMsg, petFieldErrors, `Loaded pet #${pet.id} (${pet.name}) for editing.`);
}

async function loadPets() {
  petsStatus.className = "status";
  petsStatus.textContent = "Loading pets...";
  const species = speciesFilter.value.trim();
  const path = species
    ? `/api/pets?page=${petPage}&size=${petPageSize}&species=${encodeURIComponent(species)}`
    : `/api/pets?page=${petPage}&size=${petPageSize}`;

  try {
    const pageData = await request(path);
    const rows = Array.isArray(pageData.content) ? pageData.content : [];
    petTotalPages = Math.max(pageData.totalPages || 1, 1);

    if (rows.length === 0 && petPage > 0) {
      petPage -= 1;
      return loadPets();
    }

    renderPets(rows);
    pageLabel.textContent = `Page ${petPage + 1} of ${petTotalPages}`;
    prevPageBtn.disabled = petPage <= 0;
    nextPageBtn.disabled = petPage + 1 >= petTotalPages;

    if (!species) {
      await refreshAllPetsForWorkflow();
    }
  } catch (err) {
    petsBody.replaceChildren();
    petsStatus.className = "status error";
    petsStatus.textContent = `Could not load pets: ${err.message}`;
  }
}

function renderPets(pets) {
  petsBody.replaceChildren();
  if (pets.length === 0) {
    petsStatus.textContent = "No pets found.";
    return;
  }
  const manager = isManager();
  for (const pet of pets) {
    const tr = document.createElement("tr");
    const values = [
      pet.id,
      pet.microchipNumber,
      pet.name,
      pet.species,
      pet.breed || "-",
      pet.ownerId != null ? ownerNameById(pet.ownerId) : "-"
    ];
    for (const val of values) {
      const td = document.createElement("td");
      td.textContent = String(val);
      tr.appendChild(td);
    }
    const actionTd = document.createElement("td");
    actionTd.className = "row-actions";

    const detailBtn = document.createElement("button");
    detailBtn.type = "button";
    detailBtn.textContent = "Detail";
    detailBtn.addEventListener("click", () => {
      petIdInput.value = String(pet.id);
      loadPetDetail(pet.id);
    });
    actionTd.appendChild(detailBtn);

    if (manager) {
      const editBtn = document.createElement("button");
      editBtn.type = "button";
      editBtn.textContent = "Edit";
      editBtn.addEventListener("click", () => startEditPet(pet));

      const delBtn = document.createElement("button");
      delBtn.type = "button";
      delBtn.textContent = "Delete";
      delBtn.addEventListener("click", () => handleDeletePet(pet));

      actionTd.append(editBtn, delBtn);
    }
    tr.appendChild(actionTd);
    petsBody.appendChild(tr);
  }
  petsStatus.textContent = `Showing ${pets.length} pet(s).`;
}

async function submitPet(method) {
  const microchipNumber = petMicrochip.value.trim();
  const name = petName.value.trim();
  const species = petSpecies.value.trim();
  const breed = petBreed.value.trim();
  const ownerId = petOwnerSelect.value ? Number(petOwnerSelect.value) : null;

  if (method !== "PATCH" && (!microchipNumber || !name || !species || !ownerId)) {
    setFeedback(petFormMsg, petFieldErrors, "Please fill in Microchip, Name, Species, and Owner.", "error");
    return;
  }

  let payload;
  if (method === "PATCH" && editingPet) {
    payload = {};
    if (microchipNumber !== editingPet.microchipNumber) payload.microchipNumber = microchipNumber;
    if (name !== editingPet.name) payload.name = name;
    if (species !== editingPet.species) payload.species = species;
    if (breed !== (editingPet.breed || "")) payload.breed = breed;
    if (ownerId !== editingPet.ownerId) payload.ownerId = ownerId;
    if (Object.keys(payload).length === 0) {
      setFeedback(petFormMsg, petFieldErrors, "No pet fields were changed for PATCH.", "error");
      return;
    }
  } else {
    payload = { microchipNumber, name, species, breed: breed || null, ownerId };
  }

  petSubmitBtn.disabled = true;
  petPatchBtn.disabled = true;
  setFeedback(petFormMsg, petFieldErrors, "Saving pet...");
  try {
    const path = editingPet ? `/api/pets/${editingPet.id}` : "/api/pets";
    const httpMethod = editingPet ? method : "POST";
    const saved = await request(path, {
      method: httpMethod,
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });
    const verb = editingPet ? "updated" : "created";
    resetPetForm();
    setFeedback(petFormMsg, petFieldErrors, `Pet #${saved.id} (${saved.name}) ${verb}.`, "success");
    await loadPets();
    await refreshAllPetsForWorkflow();
  } catch (err) {
    setFeedback(
      petFormMsg,
      petFieldErrors,
      `Error (${err.status || "network"}): ${err.message}`,
      "error",
      err.details && err.details.errors
    );
  } finally {
    petSubmitBtn.disabled = false;
    petPatchBtn.disabled = false;
  }
}

async function handleDeletePet(pet) {
  if (!window.confirm(`Delete pet "${pet.name}" (${pet.microchipNumber}, ID #${pet.id})?`)) {
    return;
  }
  try {
    await request(`/api/pets/${pet.id}`, { method: "DELETE" });
    if (editingPet && editingPet.id === pet.id) resetPetForm();
    setFeedback(petFormMsg, petFieldErrors, `Pet #${pet.id} (${pet.name}) deleted.`, "success");
    await loadPets();
    await refreshAllPetsForWorkflow();
  } catch (err) {
    setFeedback(petFormMsg, petFieldErrors, `Delete failed (${err.status || "network"}): ${err.message}`, "error");
  }
}

async function loadPetDetail(id) {
  const numericId = Number(id);
  if (!Number.isInteger(numericId) || numericId < 1) {
    detailStatus.className = "status error";
    detailStatus.textContent = "Please enter a valid positive Pet ID.";
    petDetailCard.hidden = true;
    return;
  }
  detailStatus.className = "status";
  detailStatus.textContent = `Loading pet #${numericId}...`;
  petDetailCard.hidden = true;
  petDetailCard.replaceChildren();
  try {
    const pet = await request(`/api/pets/${numericId}`);
    for (const [label, val] of [
      ["ID", pet.id],
      ["Microchip", pet.microchipNumber],
      ["Name", pet.name],
      ["Species", pet.species],
      ["Breed", pet.breed || "-"],
      ["Owner", pet.ownerId != null ? ownerNameById(pet.ownerId) : "-"]
    ]) {
      const p = document.createElement("p");
      const strong = document.createElement("strong");
      strong.textContent = `${label}: `;
      p.append(strong, document.createTextNode(String(val)));
      petDetailCard.appendChild(p);
    }
    petDetailCard.hidden = false;
    detailStatus.textContent = `Showing details for pet #${pet.id}.`;
  } catch (err) {
    petDetailCard.hidden = true;
    detailStatus.className = "status error";
    detailStatus.textContent = `Lookup failed (${err.status || "network"}): ${err.message}`;
  }
}

petForm.addEventListener("submit", (e) => {
  e.preventDefault();
  submitPet(editingPet ? "PUT" : "POST");
});
petPatchBtn.addEventListener("click", () => submitPet("PATCH"));
petCancelBtn.addEventListener("click", () => {
  resetPetForm();
  setFeedback(petFormMsg, petFieldErrors, "Pet form cleared.");
});

filterBtn.addEventListener("click", () => {
  petPage = 0;
  loadPets();
});
clearFilterBtn.addEventListener("click", () => {
  speciesFilter.value = "";
  petPage = 0;
  loadPets();
});
prevPageBtn.addEventListener("click", () => {
  if (petPage > 0) {
    petPage -= 1;
    loadPets();
  }
});
nextPageBtn.addEventListener("click", () => {
  if (petPage + 1 < petTotalPages) {
    petPage += 1;
    loadPets();
  }
});
lookupBtn.addEventListener("click", () => loadPetDetail(petIdInput.value));

// ============================================================================
// ATOMIC WORKFLOW: ADMINISTER VACCINE
// ============================================================================
const vaxPetSelect = document.getElementById("vaxPetSelect");
const vaxVaccineSelect = document.getElementById("vaxVaccineSelect");
const vaxDate = document.getElementById("vaxDate");
const vaxSubmitBtn = document.getElementById("vaxSubmitBtn");
const vaxFormMsg = document.getElementById("vaxFormMsg");
const vaxFieldErrors = document.getElementById("vaxFieldErrors");
const vaxStatus = document.getElementById("vaxStatus");
const vaccinesBody = document.getElementById("vaccinesBody");
const vaxRecordsBody = document.getElementById("vaxRecordsBody");

async function refreshAllPetsForWorkflow() {
  try {
    const page = await request("/api/pets?page=0&size=100");
    const pets = Array.isArray(page.content) ? page.content : [];
    const prev = vaxPetSelect.value;
    vaxPetSelect.replaceChildren();
    const ph = document.createElement("option");
    ph.value = "";
    ph.textContent = "-- Select Pet --";
    vaxPetSelect.appendChild(ph);
    for (const p of pets) {
      const opt = document.createElement("option");
      opt.value = String(p.id);
      opt.textContent = `${p.name} (${p.microchipNumber})`;
      vaxPetSelect.appendChild(opt);
    }
    if (prev) vaxPetSelect.value = prev;
  } catch (_) {}
}

async function loadVaccinesAndRecords() {
  vaxStatus.className = "status";
  vaxStatus.textContent = "Loading vaccines and vaccination records...";
  try {
    const [vaccines, records] = await Promise.all([
      request("/api/vaccines"),
      request("/api/vaccinations")
    ]);

    vaccinesBody.replaceChildren();
    const prevVax = vaxVaccineSelect.value;
    vaxVaccineSelect.replaceChildren();
    const ph = document.createElement("option");
    ph.value = "";
    ph.textContent = "-- Select Vaccine --";
    vaxVaccineSelect.appendChild(ph);

    for (const v of vaccines) {
      const tr = document.createElement("tr");
      for (const val of [v.id, v.name, v.manufacturer, v.stockDoses]) {
        const td = document.createElement("td");
        td.textContent = String(val);
        tr.appendChild(td);
      }
      vaccinesBody.appendChild(tr);

      const opt = document.createElement("option");
      opt.value = String(v.id);
      opt.textContent = `${v.name} (${v.stockDoses} doses left)`;
      vaxVaccineSelect.appendChild(opt);
    }
    if (prevVax) vaxVaccineSelect.value = prevVax;

    vaxRecordsBody.replaceChildren();
    for (const r of records) {
      const tr = document.createElement("tr");
      for (const val of [
        r.id,
        `${r.petName} (#${r.petId})`,
        `${r.vaccineName} (#${r.vaccineId})`,
        r.administeredDate,
        r.nextDueDate || "-"
      ]) {
        const td = document.createElement("td");
        td.textContent = String(val);
        tr.appendChild(td);
      }
      vaxRecordsBody.appendChild(tr);
    }
    vaxStatus.textContent = `Loaded ${vaccines.length} vaccine(s) and ${records.length} vaccination record(s).`;
  } catch (err) {
    vaxStatus.className = "status error";
    vaxStatus.textContent = `Could not load vaccination data: ${err.message}`;
  }
}

vaccineForm.addEventListener("submit", async (e) => {
  e.preventDefault();
  const petId = vaxPetSelect.value ? Number(vaxPetSelect.value) : null;
  const vaccineId = vaxVaccineSelect.value ? Number(vaxVaccineSelect.value) : null;
  const administeredDate = vaxDate.value;

  if (!petId || !vaccineId || !administeredDate) {
    setFeedback(vaxFormMsg, vaxFieldErrors, "Please select Pet, Vaccine, and Administered Date.", "error");
    return;
  }

  vaxSubmitBtn.disabled = true;
  setFeedback(vaxFormMsg, vaxFieldErrors, "Submitting atomic vaccination workflow...");
  try {
    const created = await request("/api/vaccinations", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ petId, vaccineId, administeredDate })
    });
    setFeedback(
      vaxFormMsg,
      vaxFieldErrors,
      `Recorded vaccination #${created.id} for ${created.petName}; remaining ${created.vaccineName} doses: ${created.remainingStockDoses}.`,
      "success"
    );
    await loadVaccinesAndRecords();
  } catch (err) {
    setFeedback(
      vaxFormMsg,
      vaxFieldErrors,
      `Workflow failed (${err.status || "network"}): ${err.message}`,
      "error",
      err.details && err.details.errors
    );
  } finally {
    vaxSubmitBtn.disabled = false;
  }
});

initSession();
