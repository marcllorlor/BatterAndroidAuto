const STYLES = [
  {
    id: "default",
    name: "Predeterminado",
    blurb: "El aspecto actual de Android Auto, con un fondo oscuro limpio.",
    swatch: "linear-gradient(135deg,#10141c,#1b2838 55%,#3ddc97)"
  },
  {
    id: "nothing",
    name: "Nothing OS",
    blurb: "Negro, puntos y un acento rojo. Inspirado en Nothing, no es un tema oficial.",
    swatch: "radial-gradient(#2a2a2a 1.4px, #050505 1.6px) 0 0 / 10px 10px"
  },
  {
    id: "pixel",
    name: "Google Pixel",
    blurb: "Claros Material, formas redondas y colores suaves tipo Pixel.",
    swatch: "linear-gradient(135deg,#e8f0fe,#fce8b2 50%,#c8e6c9)"
  },
  {
    id: "iphone",
    name: "iPhone",
    blurb: "Cristal oscuro y luces de color. Inspirado en iOS, no copia CarPlay.",
    swatch: "radial-gradient(circle at 30% 30%,#7b5cff, transparent 45%), radial-gradient(circle at 70% 40%,#ff5c8a, #05060a)"
  },
  {
    id: "hyperos",
    name: "HyperOS 4",
    blurb: "Azules profundos y un naranja cálido, al estilo visual de Xiaomi.",
    swatch: "linear-gradient(135deg,#071428,#1e6f8c 60%,#f28c28)"
  }
];

const state = {
  diagnostics: null,
  style: localStorage.getItem("style") || "default",
  autoWallpaper: localStorage.getItem("autoWallpaper") === "1"
};

function native() {
  return window.BatterAuto || null;
}

function toast(message) {
  const el = document.getElementById("toast");
  el.hidden = false;
  el.textContent = message;
  clearTimeout(toast._t);
  toast._t = setTimeout(() => { el.hidden = true; }, 2400);
}

function fallbackDiagnostics() {
  return {
    native: false,
    device: "Vista previa en el navegador",
    model: "preview",
    android: "—",
    hyperos: "—",
    carMode: false,
    style: state.style,
    autoWallpaper: state.autoWallpaper,
    androidAuto: { installed: true, version: "vista previa", batteryUnrestricted: false },
    maps: { installed: true, version: "vista previa", batteryUnrestricted: true },
    waze: { installed: true, version: "vista previa", batteryUnrestricted: false },
    gemini: { installed: true, version: "vista previa", batteryUnrestricted: true },
    googleApp: { installed: true, version: "vista previa", batteryUnrestricted: true },
    playServices: { installed: true, version: "vista previa", batteryUnrestricted: false },
    googleIsDefaultAssistant: true,
    geminiInstalled: true,
    geminiLikelyActive: true,
    assistantSetting: "com.google.android.googlequicksearchbox"
  };
}

function loadDiagnostics() {
  try {
    if (native()) {
      state.diagnostics = JSON.parse(native().getDiagnostics());
      state.style = state.diagnostics.style || state.style;
      state.autoWallpaper = !!state.diagnostics.autoWallpaper;
    } else {
      state.diagnostics = fallbackDiagnostics();
    }
  } catch (error) {
    state.diagnostics = fallbackDiagnostics();
    toast("No se pudo leer el diagnóstico del teléfono");
  }
  renderAll();
}

function pill(ok, yes, no) {
  return `<span class="${ok ? "ok" : "bad"}">${ok ? yes : no}</span>`;
}

function renderHome() {
  const d = state.diagnostics;
  const grid = document.getElementById("statusGrid");
  grid.innerHTML = `
    <div class="status"><strong>${d.device || d.model}</strong><span>Android ${d.android}${d.hyperos ? " · " + d.hyperos : ""}</span></div>
    <div class="status"><strong>Android Auto</strong>${pill(d.androidAuto.installed, "Instalado", "No encontrado")}</div>
    <div class="status"><strong>Gemini</strong>${pill(d.geminiInstalled, d.geminiLikelyActive ? "Listo para el coche" : "Revisar asistente", "Instalar Gemini")}</div>
    <div class="status"><strong>Batería AA</strong>${pill(d.androidAuto.batteryUnrestricted, "Sin restricciones", "HyperOS la limita")}</div>
  `;
}

function renderStyles() {
  const list = document.getElementById("styleList");
  list.innerHTML = STYLES.map((style) => `
    <article class="style-card ${style.id === state.style ? "selected" : ""}" data-style="${style.id}">
      <div class="style-swatch" style="background:${style.swatch}"></div>
      <div>
        <h3>${style.name}</h3>
        <p>${style.blurb}</p>
      </div>
    </article>
  `).join("");

  document.getElementById("carStage").dataset.style = state.style;
  document.getElementById("autoWallpaper").checked = !!state.autoWallpaper;

  list.querySelectorAll(".style-card").forEach((card) => {
    card.addEventListener("click", () => selectStyle(card.dataset.style, false));
  });
}

function selectStyle(styleId, apply) {
  state.style = styleId;
  localStorage.setItem("style", styleId);
  if (native()) native().saveStyle(styleId);
  renderStyles();
  if (!apply) return;
  if (native()) {
    const result = JSON.parse(native().applyWallpaper(styleId));
    toast(result.ok ? "Fondo aplicado. Actívalo también en el coche." : "No se pudo cambiar el fondo");
  } else {
    toast("En el Xiaomi, este botón cambia el fondo del teléfono");
  }
}

function appRow(title, info, extra) {
  if (!info.installed) {
    return `<div class="diag"><strong>${title}</strong><span class="bad">No instalada</span></div>`;
  }
  return `<div class="diag"><strong>${title}</strong><span>${info.version || "instalada"} · ${pill(info.batteryUnrestricted, "batería libre", "batería limitada")}${extra || ""}</span></div>`;
}

function renderPerf() {
  const d = state.diagnostics;
  document.getElementById("diagList").innerHTML = [
    appRow("Android Auto", d.androidAuto),
    appRow("Google Maps", d.maps),
    appRow("Waze", d.waze),
    appRow("Servicios de Google Play", d.playServices)
  ].join("");
}

function renderGemini() {
  const d = state.diagnostics;
  document.getElementById("geminiDiag").innerHTML = `
    <div class="diag"><strong>App Gemini</strong>${pill(d.geminiInstalled, "Instalada", "Falta instalarla")}</div>
    <div class="diag"><strong>Asistente predeterminado</strong>${pill(d.googleIsDefaultAssistant, "App de Google", "No es la app de Google")}</div>
    <div class="diag"><strong>Uso en el coche</strong><span>${d.geminiLikelyActive ? "Gemini puede atender el botón de voz si está elegido en Asistentes digitales de Google." : "Cambia el asistente a Gemini y vuelve a conectar Android Auto."}</span></div>
  `;
}

function renderAll() {
  renderHome();
  renderStyles();
  renderPerf();
  renderGemini();
}

function openTarget(target, pkg) {
  if (native()) {
    native().openTarget(target, pkg || null);
  } else {
    toast("Esto abre el ajuste real cuando instalas la app en el Xiaomi");
  }
}

document.querySelectorAll(".tab").forEach((tab) => {
  tab.addEventListener("click", () => {
    document.querySelectorAll(".tab").forEach((item) => item.classList.remove("active"));
    document.querySelectorAll(".panel").forEach((panel) => panel.classList.remove("active"));
    tab.classList.add("active");
    document.getElementById("panel-" + tab.dataset.tab).classList.add("active");
    window.scrollTo(0, 0);
  });
});

document.querySelectorAll("[data-open]").forEach((button) => {
  button.addEventListener("click", () => openTarget(button.dataset.open, button.dataset.pkg));
});

document.getElementById("refreshBtn").addEventListener("click", loadDiagnostics);
document.getElementById("applyStyleBtn").addEventListener("click", () => selectStyle(state.style, true));
document.getElementById("autoWallpaper").addEventListener("change", (event) => {
  const enabled = event.target.checked;
  state.autoWallpaper = enabled;
  if (state.diagnostics) state.diagnostics.autoWallpaper = enabled;
  localStorage.setItem("autoWallpaper", enabled ? "1" : "0");
  if (native()) native().setAutoWallpaper(enabled);
  toast(enabled ? "El fondo se aplicará al entrar en modo coche" : "Fondo automático desactivado");
});

window.onNativeResume = loadDiagnostics;
loadDiagnostics();
