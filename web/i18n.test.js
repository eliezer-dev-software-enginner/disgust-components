const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const i18n = require("./i18n.js");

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
    assert.equal(i18n.translateCatalog("de-DE", "ButtonVariant"), "ButtonVariant");
});
