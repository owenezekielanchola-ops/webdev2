const API_BASE = "";

const petsBody = document.getElementById("petsBody");
const statusMsg = document.getElementById("statusMsg");
const speciesFilter = document.getElementById("speciesFilter");
const loadBtn = document.getElementById("loadBtn");
const clearBtn = document.getElementById("clearBtn");

const petIdInput = document.getElementById("petIdInput");
const lookupBtn = document.getElementById("lookupBtn");
const detailStatus = document.getElementById("detailStatus");
const petDetailCard = document.getElementById("petDetailCard");

const ownersBody = document.getElementById("ownersBody");
const ownersStatus = document.getElementById("ownersStatus");

async function getJson(path) {
  const response = await fetch(`${API_BASE}${path}`);
  if (!response.ok) {
    let detail = `Request failed (${response.status})`;
    try {
      const errBody = await response.json();
      if (errBody && errBody.message) {
        detail = `${response.status}: ${errBody.message}`;
      }
    } catch (_) {
      // Keep HTTP status message when body is not JSON
    }
    const err = new Error(detail);
    err.status = response.status;
    throw err;
  }
  return response.json();
}

function renderPets(pets) {
  petsBody.replaceChildren();
  if (!Array.isArray(pets)) {
    throw new Error("Unexpected list response");
  }
  if (pets.length === 0) {
    statusMsg.textContent = "No pets found.";
    return;
  }
  for (const pet of pets) {
    const tr = document.createElement("tr");
    const values = [
      pet.id,
      pet.microchipNumber,
      pet.name,
      pet.species,
      pet.breed || "-",
      pet.ownerId != null ? pet.ownerId : "-"
    ];
    for (const val of values) {
      const td = document.createElement("td");
      td.textContent = String(val);
      tr.appendChild(td);
    }
    const actionTd = document.createElement("td");
    const detailBtn = document.createElement("button");
    detailBtn.type = "button";
    detailBtn.textContent = "View Detail";
    detailBtn.addEventListener("click", () => {
      petIdInput.value = String(pet.id);
      loadPetDetail(pet.id);
    });
    actionTd.appendChild(detailBtn);
    tr.appendChild(actionTd);
    petsBody.appendChild(tr);
  }
  statusMsg.textContent = `Loaded ${pets.length} pet(s) from MySQL.`;
}

async function fetchPets() {
  statusMsg.className = "status";
  statusMsg.textContent = "Loading pets...";
  const species = speciesFilter.value.trim();
  const path = species
    ? `/api/pets?page=0&size=20&species=${encodeURIComponent(species)}`
    : "/api/pets?page=0&size=20";

  try {
    const page = await getJson(path);
    renderPets(page.content);
  } catch (err) {
    petsBody.replaceChildren();
    statusMsg.className = "status error";
    statusMsg.textContent = `Could not load pets: ${err.message}`;
  }
}

async function loadPetDetail(id) {
  const numericId = Number(id);
  if (!Number.isInteger(numericId) || numericId < 1) {
    detailStatus.className = "status error";
    detailStatus.textContent = "Please enter a valid positive numeric Pet ID.";
    petDetailCard.hidden = true;
    return;
  }

  detailStatus.className = "status";
  detailStatus.textContent = `Loading pet #${numericId}...`;
  petDetailCard.hidden = true;
  petDetailCard.replaceChildren();

  try {
    const pet = await getJson(`/api/pets/${numericId}`);
    const fields = [
      ["ID", pet.id],
      ["Microchip", pet.microchipNumber],
      ["Name", pet.name],
      ["Species", pet.species],
      ["Breed", pet.breed || "-"],
      ["Owner ID", pet.ownerId != null ? pet.ownerId : "-"]
    ];
    for (const [label, value] of fields) {
      const p = document.createElement("p");
      const strong = document.createElement("strong");
      strong.textContent = `${label}: `;
      p.appendChild(strong);
      p.appendChild(document.createTextNode(String(value)));
      petDetailCard.appendChild(p);
    }
    petDetailCard.hidden = false;
    detailStatus.textContent = `Showing details for pet #${pet.id}.`;
  } catch (err) {
    petDetailCard.hidden = true;
    detailStatus.className = "status error";
    detailStatus.textContent = err.status === 404
      ? `Not found — ${err.message}`
      : `Could not load pet detail: ${err.message}`;
  }
}

async function fetchOwners() {
  ownersStatus.className = "status";
  ownersStatus.textContent = "Loading owners...";
  ownersBody.replaceChildren();
  try {
    const page = await getJson("/api/owners?page=0&size=20");
    const owners = page.content;
    if (!Array.isArray(owners)) {
      throw new Error("Unexpected owners response");
    }
    if (owners.length === 0) {
      ownersStatus.textContent = "No owners found.";
      return;
    }
    for (const owner of owners) {
      const tr = document.createElement("tr");
      for (const val of [owner.id, owner.fullName, owner.phone, owner.email]) {
        const td = document.createElement("td");
        td.textContent = String(val);
        tr.appendChild(td);
      }
      ownersBody.appendChild(tr);
    }
    ownersStatus.textContent = `Loaded ${owners.length} owner(s) from MySQL.`;
  } catch (err) {
    ownersStatus.className = "status error";
    ownersStatus.textContent = `Could not load owners: ${err.message}`;
  }
}

loadBtn.addEventListener("click", fetchPets);
clearBtn.addEventListener("click", () => {
  speciesFilter.value = "";
  fetchPets();
});
lookupBtn.addEventListener("click", () => loadPetDetail(petIdInput.value));

fetchPets();
fetchOwners();
