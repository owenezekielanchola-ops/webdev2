const petsBody = document.getElementById("petsBody");
const statusMsg = document.getElementById("statusMsg");
const speciesFilter = document.getElementById("speciesFilter");
const loadBtn = document.getElementById("loadBtn");
const clearBtn = document.getElementById("clearBtn");

function renderRows(pets) {
  petsBody.replaceChildren();
  if (!pets || pets.length === 0) {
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
    petsBody.appendChild(tr);
  }
  statusMsg.textContent = `Loaded ${pets.length} pet(s) from MySQL.`;
}

async function fetchPets() {
  statusMsg.className = "status";
  statusMsg.textContent = "Loading pets...";
  const species = speciesFilter.value.trim();
  const url = species
    ? `/api/pets?species=${encodeURIComponent(species)}`
    : "/api/pets";

  try {
    const res = await fetch(url);
    if (!res.ok) {
      throw new Error(`Request failed with status ${res.status}`);
    }
    const pageData = await res.json();
    renderRows(pageData.content || []);
  } catch (err) {
    petsBody.replaceChildren();
    statusMsg.className = "status error";
    statusMsg.textContent = `Could not load pets: ${err.message}`;
  }
}

loadBtn.addEventListener("click", fetchPets);
clearBtn.addEventListener("click", () => {
  speciesFilter.value = "";
  fetchPets();
});

fetchPets();
