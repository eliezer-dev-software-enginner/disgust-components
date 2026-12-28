// Each file documents an existing native Java API. The HTML only illustrates it.
const CATALOGS = {
    desktop: [
        "ButtonsPack.json", "Inputs.json", "Material.json", "Compositions.json",
        "BrazilianInputs.json", "Tooltip.json", "Icons.json", "StatusButton.json"
    ],
    android: [
        "android/ButtonsPack.json", "android/Inputs.json", "android/Material.json",
        "android/Compositions.json", "android/BrazilianInputs.json", "android/Icons.json",
        "android/StatusButton.json", "android/Carousel.json"
    ]
};

const nav = document.getElementById("nav");
const content = document.getElementById("content");
const platformSwitch = document.getElementById("platform-switch");
const languageButton = document.getElementById("language-button");
const languageMenu = document.getElementById("language-menu");
const currentLanguageFlag = document.getElementById("current-language-flag");
const currentLanguageName = document.getElementById("current-language-name");
const repositoryLink = document.getElementById("repository-link");
const i18n = window.DisgustI18n;
const components = { desktop: {}, android: {} };
let activePlatform = "desktop";
let activeComponent = "";
let activeLocale = i18n.initialLocale(localStorage, navigator.language);

function t(key, params) {
    return i18n.translate(activeLocale, key, params);
}

function tc(value) {
    return i18n.translateCatalog(activeLocale, value);
}

function setupLanguagePicker() {
    languageButton.addEventListener("click", () => setLanguageMenuOpen(languageMenu.hidden));
    languageButton.addEventListener("keydown", event => {
        if (event.key === "ArrowDown") {
            event.preventDefault();
            setLanguageMenuOpen(true);
            languageMenu.querySelector('[aria-checked="true"]')?.focus();
        }
    });
    document.addEventListener("click", event => {
        if (!event.target.closest(".language-picker")) setLanguageMenuOpen(false);
    });
    document.addEventListener("keydown", event => {
        if (event.key === "Escape" && !languageMenu.hidden) {
            setLanguageMenuOpen(false);
            languageButton.focus();
        }
    });
    applyLocale(activeLocale, false);
}

function setLanguageMenuOpen(open) {
    languageMenu.hidden = !open;
    languageButton.setAttribute("aria-expanded", String(open));
}

function rebuildLanguageMenu() {
    languageMenu.replaceChildren(...i18n.LANGUAGES.map(language => {
        const option = document.createElement("button");
        option.type = "button";
        option.className = "language-option";
        option.setAttribute("role", "menuitemradio");
        option.setAttribute("aria-checked", String(language.locale === activeLocale));
        option.lang = language.locale;
        option.innerHTML = `<img src="flags/${language.flag}" alt=""><span>${language.name}</span>`;
        option.addEventListener("click", () => applyLocale(language.locale));
        return option;
    }));
}

function applyLocale(locale, persist = true) {
    activeLocale = i18n.normalizeLocale(locale);
    const language = i18n.LANGUAGES.find(item => item.locale === activeLocale);
    document.documentElement.lang = activeLocale;
    document.title = t("pageTitle");
    currentLanguageFlag.src = `flags/${language.flag}`;
    currentLanguageName.textContent = language.name;
    languageButton.setAttribute("aria-label", `${t("language")}: ${language.name}`);
    repositoryLink.setAttribute("aria-label", t("repository"));
    repositoryLink.title = t("repository");
    platformSwitch.setAttribute("aria-label", t("platform"));
    rebuildLanguageMenu();
    setLanguageMenuOpen(false);
    if (persist) {
        try { localStorage.setItem(i18n.STORAGE_KEY, activeLocale); } catch { /* Storage can be disabled. */ }
    }
    if (activeComponent) render(activeComponent);
}

async function loadAll() {
    for (const [platform, files] of Object.entries(CATALOGS)) {
        for (const file of files) {
            const res = await fetch(`jsons/${file}`);
            if (!res.ok) throw new Error(t("loadFileError", { file }));
            const data = await res.json();
            components[platform][data.component] = data;
        }
    }

    platformSwitch.addEventListener("click", event => {
        const platform = event.target.dataset.platform;
        if (platform && CATALOGS[platform]) selectPlatform(platform);
    });

    const route = parseRoute();
    activePlatform = route.platform;
    rebuildNav();
    render(components[activePlatform][route.component]
        ? route.component : Object.keys(components[activePlatform])[0]);
}

function parseRoute() {
    const hash = decodeURIComponent(location.hash.replace(/^#/, ""));
    const [candidate, ...rest] = hash.split("/");
    if (CATALOGS[candidate]) return { platform: candidate, component: rest.join("/") };
    return { platform: "desktop", component: hash };
}

function selectPlatform(platform) {
    activePlatform = platform;
    rebuildNav();
    // Keeps the open component when the other platform documents it too.
    render(components[platform][activeComponent]
        ? activeComponent : Object.keys(components[platform])[0]);
}

function rebuildNav() {
    nav.replaceChildren();
    Object.values(components[activePlatform]).forEach(data => {
        const link = document.createElement("a");
        link.href = routeFor(activePlatform, data.component);
        link.textContent = data.component;
        link.onclick = event => { event.preventDefault(); render(data.component); };
        nav.appendChild(link);
    });
    platformSwitch.querySelectorAll("button").forEach(button =>
        button.classList.toggle("active", button.dataset.platform === activePlatform));
}

function routeFor(platform, component) {
    return platform === "desktop" ? `#${component}` : `#${platform}/${component}`;
}

function renderLoadError(error) {
    content.innerHTML = `<div class="load-error"><strong>${t("loadError")}</strong><span>${escapeHtml(error.message)}</span></div>`;
}

function render(name) {
    const data = components[activePlatform][name];
    if (!data) return;
    activeComponent = name;

    document.querySelectorAll("#nav a").forEach(a =>
        a.classList.toggle("active", a.textContent === name)
    );
    location.hash = routeFor(activePlatform, name);

    const platformLabel = activePlatform === "android" ? "Android" : "Desktop";
    const platformDetail = t(activePlatform === "android" ? "androidDetail" : "desktopDetail");

    content.innerHTML = `
        <div class="documentation-notice">
            <strong>${t("nativeReference", { platform: platformLabel })}</strong>
            <span>${platformDetail} ${t("docsOnly")}</span>
        </div>
        <h1>${data.component}</h1>
        ${data.package ? `<p class="package-name"><code>${data.package}</code></p>` : ""}
        <p class="component-description">${escapeHtml(tc(data.description))}</p>
        ${renderExamples(data)}
        ${renderPropsTable(data)}
        ${renderEnums(data)}
        ${renderConstraints(data)}
        ${renderShortcuts(data)}
    `;
    content.querySelectorAll(".copy-btn").forEach(btn =>
        btn.addEventListener("click", onCopyClick)
    );
}

function renderExamples(data) {
    if (!data.examples?.length) return "";
    return data.examples.map(ex => `
        <h2>${escapeHtml(tc(ex.title))}</h2>
        <p class="example-description">${escapeHtml(tc(ex.description))}</p>
        ${ex.preview ? renderPreview(ex.preview, data.palette) : ""}
        ${codeBlock(ex.code)}
    `).join("");
}

function renderPreview(items, palette) {
    const controls = items.map(item => item.control
        ? renderPreviewInput(item)
        : renderPreviewButton(item, palette)).join("");
    return `<div class="preview-box">${controls}</div>`;
}

function renderPreviewInput(item) {
    const id = `preview-${item.control}-${item.label || item.placeholder || "field"}`
        .toLowerCase().replace(/[^a-z0-9-]+/g, "-");
    const label = item.label ? `<label for="${id}">${escapeHtml(tc(item.label))}</label>` : "";
    const value = escapeAttribute(tc(item.value || ""));
    const placeholder = escapeAttribute(tc(item.placeholder || ""));

    let control;
    switch (item.control) {
        case "alert":
            return `<div class="preview-alert preview-${item.severity || "info"}"><strong>${escapeHtml((item.severity || "info").toUpperCase())}</strong><span>${escapeHtml(tc(item.text))}</span></div>`;
        case "chip":
            return `<span class="preview-chip preview-${item.severity || "info"}">${escapeHtml(tc(item.text))}</span>`;
        case "avatar":
            return `<span class="preview-avatar">${escapeHtml(tc(item.text))}</span>`;
        case "badge":
            return `<span class="preview-badge-wrap"><span class="preview-avatar">${escapeHtml(tc(item.text || "UI"))}</span><span class="preview-badge">${escapeHtml(String(item.count))}</span></span>`;
        case "breadcrumbs":
            return `<nav class="preview-breadcrumbs">${(item.items || []).map((part, index, all) => `<span class="${index === all.length - 1 ? "current" : ""}">${escapeHtml(tc(part))}</span>`).join("<b>/</b>")}</nav>`;
        case "divider":
            return `<hr class="preview-divider">`;
        case "paper":
            return `<div class="preview-paper"><strong>${escapeHtml(tc(item.title))}</strong><span>${escapeHtml(tc(item.text || ""))}</span></div>`;
        case "dialog":
            return `<div class="preview-dialog"><strong>${escapeHtml(tc(item.title))}</strong><span>${escapeHtml(tc(item.text))}</span><button>${t("close")}</button></div>`;
        case "alertDialog": {
            const [dismiss, confirm] = item.options;
            return `<div class="preview-alert-dialog"><div class="preview-alert-dialog-card"><strong>${escapeHtml(tc(item.title))}</strong><span>${escapeHtml(tc(item.text))}</span><div class="preview-alert-dialog-actions"><button>${escapeHtml(tc(dismiss))}</button><button class="danger">${escapeHtml(tc(confirm))}</button></div></div></div>`;
        }
        case "snackbar":
            return `<div class="preview-snackbar">${escapeHtml(tc(item.text))}</div>`;
        case "accordion":
            return `<details class="preview-accordion" open><summary>${escapeHtml(tc(item.title))}</summary><p>${escapeHtml(tc(item.text))}</p></details>`;
        case "tabs":
            return `<div class="preview-tabs">${(item.items || []).map((part, index) => `<span class="${index === (item.selected || 0) ? "active" : ""}">${escapeHtml(tc(part))}</span>`).join("")}</div>`;
        case "progress":
            return `<div class="preview-progress"><span style="width:${Number(item.value) || 0}%"></span><b>${Number(item.value) || 0}%</b></div>`;
        case "tooltip":
            return `<span class="preview-tooltip"><button>${escapeHtml(tc(item.label))}</button><span>${escapeHtml(tc(item.text))}</span></span>`;
        case "details":
            return `<div class="preview-details"><strong>${escapeHtml(tc(item.label))}</strong><span>${escapeHtml(tc(item.value))}</span></div>`;
        case "title":
            return `<div class="preview-title"><strong>${escapeHtml(tc(item.text))}</strong><span>${escapeHtml(tc(item.subtitle || ""))}</span></div>`;
        case "image-selector":
            return `<div class="preview-image-selector"><div>▧</div><strong>${escapeHtml(tc(item.label))}</strong><button>${t("selectImage")}</button></div>`;
        case "menu-item":
            return `<div class="preview-menu-item"><iconify-icon icon="feather:${item.icon || "box"}"></iconify-icon><span>${escapeHtml(tc(item.label))}</span></div>`;
        case "status-button":
            return `<span class="preview-status-button"><button class="preview-btn btn-size-medium btn-style-outlined">${escapeHtml(tc(item.text))}</button><span class="preview-status-dot" aria-hidden="true"></span></span>`;
        case "carousel":
            return `<div class="preview-carousel"><div class="preview-carousel-image" aria-hidden="true">▧</div><span>${escapeHtml(tc(item.text))}</span><div class="preview-carousel-bars" aria-hidden="true">${Array.from({ length: item.count }, (_, index) => `<i class="${index === (item.selected || 0) ? "active" : ""}"></i>`).join("")}</div></div>`;
        case "bell":
            return `<span class="preview-bell"><span class="preview-bell-circle"><iconify-icon icon="feather:bell"></iconify-icon></span>${Number(item.value) > 0 ? `<b class="preview-bell-badge">${escapeHtml(String(item.value))}</b>` : ""}</span>`;
        case "icon-grid":
            return `<div class="preview-icon-grid">${(item.items || []).map(icon => `<div><iconify-icon icon="feather:${icon.name}"></iconify-icon><span>${escapeHtml(tc(icon.label))}</span></div>`).join("")}</div>`;
        case "password":
            control = `<input id="${id}" type="password" value="${value}" placeholder="${placeholder}">`;
            break;
        case "textarea":
            control = `<textarea id="${id}" placeholder="${placeholder}" rows="4">${escapeHtml(tc(item.value || ""))}</textarea>`;
            break;
        case "select":
            control = `<select id="${id}">${(item.options || []).map(option =>
                `<option${option === item.value ? " selected" : ""}>${escapeHtml(tc(option))}</option>`).join("")}</select>`;
            break;
        case "checkbox":
            return `<label class="preview-check"><input type="checkbox" ${item.checked ? "checked" : ""}> ${escapeHtml(tc(item.label))}</label>`;
        case "switch":
            return `<label class="preview-switch"><input type="checkbox" ${item.checked ? "checked" : ""}><span></span>${escapeHtml(tc(item.label))}</label>`;
        case "radio":
            return `<fieldset class="preview-radio"><legend>${escapeHtml(tc(item.label))}</legend>${(item.options || []).map((option, index) =>
                `<label><input type="radio" name="${id}" ${index === 0 ? "checked" : ""}> ${escapeHtml(tc(option))}</label>`).join("")}</fieldset>`;
        case "range":
            control = `<input id="${id}" type="range" min="${item.min}" max="${item.max}" value="${item.value}">`;
            break;
        case "date":
            control = `<input id="${id}" type="date" value="${value}">`;
            break;
        case "search":
            control = `<span class="preview-search"><iconify-icon icon="feather:search"></iconify-icon><input id="${id}" type="search" value="${value}" placeholder="${placeholder}"></span>`;
            break;
        default:
            control = `<input id="${id}" type="text" value="${value}" placeholder="${placeholder}">`;
    }
    return `<div class="preview-field ${item.wide ? "preview-field-wide" : ""}">${label}${control}</div>`;
}

function renderPreviewButton(item, palette) {
    const colors = palette || {
        PRIMARY: "#2563eb", SECONDARY: "#64748b", SUCCESS: "#10b981",
        WARNING: "#f59e0b", DANGER: "#ef4444", DISABLED: "#64748b",
        textOnFilled: "#ffffff"
    };
    const color = colors[item.variant] || colors.PRIMARY;
    const style = item.style || "FILLED";
    const size = item.size || "MEDIUM";
    const disabled = item.variant === "DISABLED";

    const sizeClass = `btn-size-${size.toLowerCase()}`;
    const styleClass = `btn-style-${style.toLowerCase()}`;
    const widthStyle = item.fillWidth ? "width: 100%; display: block;" : "";

    let colorStyle;
    if (style === "FILLED") {
        colorStyle = `background:${color}; color:${colors.textOnFilled}; border:1px solid ${color};`;
    } else if (style === "OUTLINED") {
        colorStyle = `background:transparent; color:${color}; border:1px solid ${color};`;
    } else {
        colorStyle = `background:transparent; color:${color}; border:1px solid transparent;`;
    }

    const iconTag = item.icon
        ? `<iconify-icon icon="feather:${item.icon.name}" class="preview-icon"></iconify-icon>`
        : "";
    const iconStart = item.icon?.position === "start" ? iconTag : "";
    const iconEnd = item.icon?.position === "end" ? iconTag : "";

    return `
        <button class="preview-btn ${sizeClass} ${styleClass}" style="${colorStyle} ${widthStyle}" ${disabled ? "disabled" : ""}>
            ${iconStart}${escapeHtml(tc(item.text))}${iconEnd}
        </button>
    `;
}

function codeBlock(code) {
    return `
        <div class="code-block">
            <button class="copy-btn">${t("copy")}</button>
            <pre><code class="language-java">${highlightJava(code)}</code></pre>
        </div>
    `;
}

function highlightJava(code) {
    const tokens = [];
    const protectedCode = String(code).replace(
        /(\/\/[^\n]*|\/\*[\s\S]*?\*\/|"(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*')/g,
        token => {
            const kind = token.startsWith("//") || token.startsWith("/*") ? "comment" : "string";
            tokens.push(`<span class="token-${kind}">${escapeHtml(token)}</span>`);
            return String.fromCodePoint(0xE000 + tokens.length - 1);
        }
    );

    let highlighted = escapeHtml(protectedCode)
        .replace(/\b(var|new|return|public|private|protected|static|final|class|record|enum|extends|implements|import|package|true|false|null|this)\b/g,
            '<span class="token-keyword">$1</span>')
        .replace(/\b(State|String|InputProps|InputsPack|Material|Severity|Pack|Tooltip|Feather|Icon|Component|List|LocalDate|Double|Boolean|RadioGroup|Option|Tabs|Page|Color)\b/g,
            '<span class="token-type">$1</span>')
        .replace(/\b([a-zA-Z_$][\w$]*)(?=\()/g, '<span class="token-method">$1</span>')
        .replace(/\b(\d+(?:\.\d+)?)\b/g, '<span class="token-number">$1</span>');

    return highlighted.replace(/[\uE000-\uF8FF]/g,
        marker => tokens[marker.codePointAt(0) - 0xE000]);
}

function renderPropsTable(data) {
    if (!data.props) return "";
    const rows = Object.entries(data.props).map(([name, p]) => `
        <tr>
            <td><code>${name}</code>${p.required ? `<span class="badge badge-required">${t("required")}</span>` : ""}</td>
            <td><code>${escapeHtml(p.enumRef || p.type)}</code></td>
            <td>${p.default !== undefined ? `<code>${p.default}</code>` : "—"}</td>
            <td>${escapeHtml(tc(p.description))}</td>
        </tr>
    `).join("");

    return `
        <h2>${t("props")}</h2>
        <table>
            <thead>
                <tr><th>${t("name")}</th><th>${t("type")}</th><th>${t("default")}</th><th>${t("description")}</th></tr>
            </thead>
            <tbody>${rows}</tbody>
        </table>
    `;
}

function renderEnums(data) {
    if (!data.enums) return "";
    return Object.entries(data.enums).map(([enumName, values]) => `
        <h2>${enumName}</h2>
        <div>${values.map(v => `<span class="enum-pill">${v.value}</span>`).join("")}</div>
    `).join("");
}

function renderConstraints(data) {
    if (!data.constraints?.length) return "";
    return `
        <h2>${t("rules")} <span class="muted">${t("runtimeValidated")}</span></h2>
        <ul class="constraints-list">
            ${data.constraints.map(c => `<li>${escapeHtml(tc(c))}</li>`).join("")}
        </ul>
    `;
}

function renderShortcuts(data) {
    if (!data.shortcuts?.length) return "";
    const items = data.shortcuts.map(s => `
        <div class="shortcut-item">
            <div class="shortcut-name">${s.name}</div>
            ${s.overloads.map(o => `
                <div class="shortcut-overload">(${o.params.join(", ")})</div>
            `).join("")}
        </div>
    `).join("");

    return `<h2>${t("staticShortcuts")}</h2>${items}`;
}

async function onCopyClick(e) {
    const button = e.currentTarget;
    const code = button.nextElementSibling.textContent;
    button.disabled = true;
    try {
        await navigator.clipboard.writeText(code);
        button.textContent = t("copied");
    } catch {
        button.textContent = t("copyError");
    } finally {
        setTimeout(() => {
            button.textContent = t("copy");
            button.disabled = false;
        }, 1500);
    }
}

function escapeHtml(str) {
    return String(str)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;");
}

function escapeAttribute(str) {
    return escapeHtml(String(str)).replace(/"/g, "&quot;");
}

window.addEventListener("hashchange", () => {
    const route = parseRoute();
    if (!components[route.platform]?.[route.component]) return;
    if (route.platform !== activePlatform) {
        activePlatform = route.platform;
        rebuildNav();
    }
    render(route.component);
});

setupLanguagePicker();
loadAll().catch(renderLoadError);
