const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const catalogMessages = require("./catalog-i18n.js");
const i18n = require("./i18n.js");

const untranslatedPreviewValues = new Set([
    "30110-028", "123.456.789-09", "12.345.678/0001-90", "12.ABC.345/01DE-90",
    "(31) 99876-5432", "R$ 1.250,90", "R$ 5.000,00", "1024", "12", "149,90",
    "ABC-10", "2026-11-12", "123.456.789-01", "2026-12-01"
]);

function renderedCatalogStrings(data) {
    const strings = new Set();
    const add = value => { if (typeof value === "string" && value) strings.add(value); };
    add(data.description);
    for (const example of data.examples || []) {
        add(example.title);
        add(example.description);
        for (const item of example.preview || []) {
            for (const field of ["text", "title", "subtitle", "label", "value", "placeholder"]) add(item[field]);
            for (const entry of item.items || []) add(typeof entry === "string" ? entry : entry.label);
            for (const option of item.options || []) add(option);
        }
    }
    for (const property of Object.values(data.props || {})) add(property.description);
    for (const constraint of data.constraints || []) add(constraint);
    return strings;
}

test("offers every supported locale with a local flag under 2 MB", () => {
    assert.deepEqual(i18n.LANGUAGES.map(language => language.locale),
        ["pt-BR", "en-US", "es-ES", "fr-FR", "de-DE", "zh-CN", "ja-JP"]);

    for (const language of i18n.LANGUAGES) {
        const flag = path.join(__dirname, "flags", language.flag);
        assert.ok(fs.existsSync(flag), `${language.locale} flag is missing`);
        assert.ok(fs.statSync(flag).size <= 2 * 1024 * 1024, `${language.locale} flag exceeds 2 MB`);
    }
});

test("all locales contain the complete interface message set", () => {
    const expectedKeys = Object.keys(i18n.messages[i18n.DEFAULT_LOCALE]).sort();
    for (const language of i18n.LANGUAGES) {
        assert.deepEqual(Object.keys(i18n.messages[language.locale]).sort(), expectedKeys,
            `${language.locale} has missing or unexpected messages`);
    }
});

test("all locales cover every rendered catalog string", () => {
    const expected = new Set();
    const jsonRoot = path.join(__dirname, "jsons");
    for (const file of fs.readdirSync(jsonRoot, { recursive: true }).filter(file => file.endsWith(".json"))) {
        const data = JSON.parse(fs.readFileSync(path.join(jsonRoot, file), "utf8"));
        for (const value of renderedCatalogStrings(data)) {
            if (!untranslatedPreviewValues.has(value)) expected.add(value);
        }
    }

    for (const language of i18n.LANGUAGES.filter(language => language.locale !== i18n.DEFAULT_LOCALE)) {
        const missing = [...expected].filter(value => !Object.hasOwn(catalogMessages[language.locale], value));
        assert.deepEqual(missing, [], `${language.locale} is missing rendered catalog strings`);
    }
});

test("technical identifiers remain unchanged in every locale", () => {
    const identifiers = ["ADD", "CALENDAR", "CEP", "CNPJ", "CPF", "CUSTOM", "DELETE", "EDIT",
        "IMAGE", "MD", "PDF", "SAVE", "SEARCH", "SEND", "SETTINGS", "TRASH_2", "UI", "USER"];
    for (const translations of Object.values(catalogMessages)) {
        for (const identifier of identifiers) assert.equal(translations[identifier], identifier);
    }
});

test("normalizes regional browser locales and falls back to Brazilian Portuguese", () => {
    assert.equal(i18n.normalizeLocale("en-GB"), "en-US");
    assert.equal(i18n.normalizeLocale("es-MX"), "es-ES");
    assert.equal(i18n.normalizeLocale("xx-YY"), "pt-BR");
    assert.equal(i18n.initialLocale({ getItem: () => "ja-JP" }, "fr-FR"), "ja-JP");
});

test("interpolates translated messages", () => {
    assert.equal(i18n.translate("en-US", "nativeReference", { platform: "Desktop" }),
        "Native reference · Desktop");
    assert.equal(i18n.translate("zh-CN", "loadFileError", { file: "Inputs.json" }),
        "无法加载 Inputs.json");
});

test("localizes catalog copy without changing technical identifiers", () => {
    assert.equal(i18n.translateCatalog("es-ES", "Salvar"), "Guardar");
    assert.equal(i18n.translateCatalog("ja-JP", "Full width"), "全幅");
    assert.equal(i18n.translateCatalog("zh-CN", "Sizes"), "尺寸");
    assert.equal(i18n.translateCatalog("en-US", "Entregar no período da manhã."), "Deliver in the morning.");
    assert.equal(i18n.translateCatalog("de-DE", "ButtonVariant"), "ButtonVariant");
});
