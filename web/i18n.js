(function (root) {
    "use strict";

    const STORAGE_KEY = "disgust.locale";
    const DEFAULT_LOCALE = "pt-BR";
    const LANGUAGES = [
        { locale: "pt-BR", name: "Português", flag: "br.svg" },
        { locale: "en-US", name: "English", flag: "us.svg" },
        { locale: "es-ES", name: "Español", flag: "es.svg" },
        { locale: "fr-FR", name: "Français", flag: "fr.svg" },
        { locale: "de-DE", name: "Deutsch", flag: "de.svg" },
        { locale: "zh-CN", name: "中文", flag: "cn.svg" },
        { locale: "ja-JP", name: "日本語", flag: "jp.svg" }
    ];

    const messages = {
        "pt-BR": {
            pageTitle: "Disgust Components — Documentação nativa", language: "Idioma", repository: "Repositório no GitHub",
            platform: "Plataforma", loadFileError: "Não foi possível carregar {file}",
            loadError: "Falha ao carregar o catálogo.", nativeReference: "Referência nativa · {platform}",
            desktopDetail: "As prévias ilustram controles renderizados por JavaFX; os exemplos usam o artefato desktop existente.",
            androidDetail: "As prévias ilustram controles renderizados pela bridge Android nativa; os exemplos usam o artefato disgust-components-android.",
            docsOnly: "Este site é apenas a documentação compartilhada, não uma biblioteca web.",
            copy: "Copiar", copied: "Copiado!", copyError: "Não foi possível copiar",
            props: "Props", name: "Nome", type: "Tipo", default: "Padrão", description: "Descrição",
            required: "obrigatório", rules: "Regras", runtimeValidated: "validadas em runtime",
            staticShortcuts: "Atalhos estáticos", close: "Fechar", selectImage: "Selecionar imagem"
        },
        "en-US": {
            pageTitle: "Disgust Components — Native documentation", language: "Language", repository: "GitHub repository",
            platform: "Platform", loadFileError: "Could not load {file}", loadError: "Failed to load the catalog.",
            nativeReference: "Native reference · {platform}",
            desktopDetail: "The previews illustrate controls rendered by JavaFX; the examples use the existing desktop artifact.",
            androidDetail: "The previews illustrate controls rendered by the native Android bridge; the examples use the disgust-components-android artifact.",
            docsOnly: "This site is shared documentation only, not a web library.", copy: "Copy", copied: "Copied!",
            copyError: "Could not copy", props: "Props", name: "Name", type: "Type", default: "Default",
            description: "Description", required: "required", rules: "Rules", runtimeValidated: "validated at runtime",
            staticShortcuts: "Static shortcuts", close: "Close", selectImage: "Select image"
        },
        "es-ES": {
            pageTitle: "Disgust Components — Documentación nativa", language: "Idioma", repository: "Repositorio en GitHub",
            platform: "Plataforma", loadFileError: "No se pudo cargar {file}", loadError: "Error al cargar el catálogo.",
            nativeReference: "Referencia nativa · {platform}",
            desktopDetail: "Las vistas previas ilustran controles renderizados por JavaFX; los ejemplos usan el artefacto de escritorio existente.",
            androidDetail: "Las vistas previas ilustran controles renderizados por el puente nativo de Android; los ejemplos usan el artefacto disgust-components-android.",
            docsOnly: "Este sitio es solo la documentación compartida, no una biblioteca web.", copy: "Copiar", copied: "¡Copiado!",
            copyError: "No se pudo copiar", props: "Propiedades", name: "Nombre", type: "Tipo", default: "Predeterminado",
            description: "Descripción", required: "obligatorio", rules: "Reglas", runtimeValidated: "validadas en tiempo de ejecución",
            staticShortcuts: "Atajos estáticos", close: "Cerrar", selectImage: "Seleccionar imagen"
        },
        "fr-FR": {
            pageTitle: "Disgust Components — Documentation native", language: "Langue", repository: "Dépôt GitHub",
            platform: "Plateforme", loadFileError: "Impossible de charger {file}", loadError: "Échec du chargement du catalogue.",
            nativeReference: "Référence native · {platform}",
            desktopDetail: "Les aperçus illustrent des contrôles rendus par JavaFX ; les exemples utilisent l’artefact desktop existant.",
            androidDetail: "Les aperçus illustrent des contrôles rendus par le pont Android natif ; les exemples utilisent l’artefact disgust-components-android.",
            docsOnly: "Ce site est uniquement la documentation partagée, pas une bibliothèque web.", copy: "Copier", copied: "Copié !",
            copyError: "Copie impossible", props: "Propriétés", name: "Nom", type: "Type", default: "Valeur par défaut",
            description: "Description", required: "obligatoire", rules: "Règles", runtimeValidated: "validées à l’exécution",
            staticShortcuts: "Raccourcis statiques", close: "Fermer", selectImage: "Sélectionner une image"
        },
        "de-DE": {
            pageTitle: "Disgust Components — Native Dokumentation", language: "Sprache", repository: "GitHub-Repository",
            platform: "Plattform", loadFileError: "{file} konnte nicht geladen werden", loadError: "Der Katalog konnte nicht geladen werden.",
            nativeReference: "Native Referenz · {platform}",
            desktopDetail: "Die Vorschauen zeigen von JavaFX gerenderte Steuerelemente; die Beispiele verwenden das vorhandene Desktop-Artefakt.",
            androidDetail: "Die Vorschauen zeigen von der nativen Android-Bridge gerenderte Steuerelemente; die Beispiele verwenden das Artefakt disgust-components-android.",
            docsOnly: "Diese Website ist nur die gemeinsame Dokumentation, keine Webbibliothek.", copy: "Kopieren", copied: "Kopiert!",
            copyError: "Kopieren fehlgeschlagen", props: "Eigenschaften", name: "Name", type: "Typ", default: "Standard",
            description: "Beschreibung", required: "erforderlich", rules: "Regeln", runtimeValidated: "zur Laufzeit validiert",
            staticShortcuts: "Statische Kurzformen", close: "Schließen", selectImage: "Bild auswählen"
        },
        "zh-CN": {
            pageTitle: "Disgust Components — 原生文档", language: "语言", repository: "GitHub 代码仓库",
            platform: "平台", loadFileError: "无法加载 {file}", loadError: "加载目录失败。",
            nativeReference: "原生参考 · {platform}",
            desktopDetail: "预览展示了 JavaFX 渲染的控件；示例使用现有的桌面端构件。",
            androidDetail: "预览展示了原生 Android 桥接渲染的控件；示例使用 disgust-components-android 构件。",
            docsOnly: "本站仅提供共享文档，不是 Web 组件库。", copy: "复制", copied: "已复制！",
            copyError: "无法复制", props: "属性", name: "名称", type: "类型", default: "默认值",
            description: "说明", required: "必填", rules: "规则", runtimeValidated: "运行时验证",
            staticShortcuts: "静态快捷方法", close: "关闭", selectImage: "选择图像"
        },
        "ja-JP": {
            pageTitle: "Disgust Components — ネイティブドキュメント", language: "言語", repository: "GitHub リポジトリ",
            platform: "プラットフォーム", loadFileError: "{file} を読み込めません", loadError: "カタログの読み込みに失敗しました。",
            nativeReference: "ネイティブリファレンス · {platform}",
            desktopDetail: "プレビューは JavaFX でレンダリングされるコントロールを示し、例は既存のデスクトップアーティファクトを使用します。",
            androidDetail: "プレビューはネイティブ Android ブリッジでレンダリングされるコントロールを示し、例は disgust-components-android を使用します。",
            docsOnly: "このサイトは共通ドキュメントであり、Web ライブラリではありません。", copy: "コピー", copied: "コピーしました！",
            copyError: "コピーできません", props: "プロパティ", name: "名前", type: "型", default: "デフォルト",
            description: "説明", required: "必須", rules: "ルール", runtimeValidated: "実行時に検証",
            staticShortcuts: "静的ショートカット", close: "閉じる", selectImage: "画像を選択"
        }
    };

    // Catalog strings stay beside the interface translations while Java code,
    // API names, enum values and package names deliberately remain unchanged.
    const builtInCatalogMessages = {
        "en-US": {
            "Botão com variações de cor semântica, preenchimento e tamanho, inspirado na API do MUI Button.": "Button with semantic color, fill, and size variants, inspired by the MUI Button API.",
            "Conteúdo textual do botão.": "Button text content.", "Cor semântica do botão.": "Semantic button color.",
            "Preenchimento visual — equivalente ao 'variant' do MUI (contained/outlined/text).": "Visual style — equivalent to MUI's variant (contained/outlined/text).",
            "Tamanho do botão — controla padding e fontSize, não a altura fixa.": "Button size — controls padding and fontSize, not a fixed height.",
            "Estica o botão na largura disponível do pai.": "Stretches the button to the parent's available width.",
            "Ícone exibido antes do texto. Mutuamente exclusivo com iconEnd.": "Icon shown before the text. Mutually exclusive with iconEnd.",
            "Ícone exibido depois do texto. Mutuamente exclusivo com iconStart.": "Icon shown after the text. Mutually exclusive with iconStart.",
            "Navega via Redirect.to(href) ao clicar. Mutuamente exclusivo com onClick.": "Navigates through Redirect.to(href) on click. Mutually exclusive with onClick.",
            "Callback executado ao clicar. Mutuamente exclusivo com href.": "Callback run on click. Mutually exclusive with href.",
            "iconStart e iconEnd são mutuamente exclusivos": "iconStart and iconEnd are mutually exclusive",
            "href e onClick são mutuamente exclusivos": "href and onClick are mutually exclusive",
            "href ou onClick é obrigatório — ao menos um deve ser definido": "href or onClick is required — at least one must be set",
            "Três estilos de preenchimento: filled, outlined e text.": "Three styles: filled, outlined, and text.",
            "Variação de cor semântica sobre o estilo FILLED.": "Semantic color variants for the FILLED style.",
            "Três tamanhos: small, medium (padrão) e large — afetam padding e fontSize, não a altura fixa.": "Three sizes: small, medium (default), and large — they affect padding and fontSize, not a fixed height.",
            "Ícone no início ou no fim do texto.": "Icon before or after the text.",
            "Navega para uma rota ao clicar, em vez de executar um callback.": "Navigates to a route on click instead of running a callback.",
            "Salvar": "Save", "Ir para produtos": "Go to products", "Variant": "Variant", "Color": "Color", "Sizes": "Sizes", "Icons": "Icons", "Full width": "Full width", "Link button": "Link button"
        },
        "es-ES": {
            "Botão com variações de cor semântica, preenchimento e tamanho, inspirado na API do MUI Button.": "Botón con variantes de color semántico, relleno y tamaño, inspirado en la API MUI Button.",
            "Conteúdo textual do botão.": "Contenido textual del botón.", "Cor semântica do botão.": "Color semántico del botón.",
            "Preenchimento visual — equivalente ao 'variant' do MUI (contained/outlined/text).": "Estilo visual, equivalente a variant de MUI (contained/outlined/text).",
            "Tamanho do botão — controla padding e fontSize, não a altura fixa.": "Tamaño del botón: controla padding y fontSize, no una altura fija.",
            "Estica o botão na largura disponível do pai.": "Extiende el botón al ancho disponible del contenedor.",
            "Ícone exibido antes do texto. Mutuamente exclusivo com iconEnd.": "Icono antes del texto. Excluyente con iconEnd.",
            "Ícone exibido depois do texto. Mutuamente exclusivo com iconStart.": "Icono después del texto. Excluyente con iconStart.",
            "Navega via Redirect.to(href) ao clicar. Mutuamente exclusivo com onClick.": "Navega mediante Redirect.to(href) al pulsar. Excluyente con onClick.",
            "Callback executado ao clicar. Mutuamente exclusivo com href.": "Callback ejecutado al pulsar. Excluyente con href.",
            "iconStart e iconEnd são mutuamente exclusivos": "iconStart e iconEnd son excluyentes",
            "href e onClick são mutuamente exclusivos": "href y onClick son excluyentes",
            "href ou onClick é obrigatório — ao menos um deve ser definido": "href u onClick es obligatorio; debe definirse al menos uno",
            "Três estilos de preenchimento: filled, outlined e text.": "Tres estilos: filled, outlined y text.",
            "Variação de cor semântica sobre o estilo FILLED.": "Variantes de color semántico para el estilo FILLED.",
            "Três tamanhos: small, medium (padrão) e large — afetam padding e fontSize, não a altura fixa.": "Tres tamaños: small, medium (predeterminado) y large; afectan a padding y fontSize, no a una altura fija.",
            "Ícone no início ou no fim do texto.": "Icono al inicio o al final del texto.",
            "Navega para uma rota ao clicar, em vez de executar um callback.": "Navega a una ruta al pulsar en vez de ejecutar un callback.",
            "Salvar": "Guardar", "Ir para produtos": "Ir a productos", "Variant": "Variante", "Color": "Color", "Sizes": "Tamaños", "Icons": "Iconos", "Full width": "Ancho completo", "Link button": "Botón de enlace",
            "Contained": "Contenido", "Outlined": "Delineado", "Text": "Texto", "Primary": "Primario", "Success": "Éxito", "Danger": "Peligro", "Secondary": "Secundario", "Small": "Pequeño", "Medium": "Mediano", "Large": "Grande", "Delete": "Eliminar", "Send": "Enviar"
        },
        "fr-FR": {
            "Botão com variações de cor semântica, preenchimento e tamanho, inspirado na API do MUI Button.": "Bouton avec variantes de couleur sémantique, de style et de taille, inspiré de l’API MUI Button.",
            "Conteúdo textual do botão.": "Texte du bouton.", "Cor semântica do botão.": "Couleur sémantique du bouton.",
            "Preenchimento visual — equivalente ao 'variant' do MUI (contained/outlined/text).": "Style visuel, équivalent au variant MUI (contained/outlined/text).",
            "Tamanho do botão — controla padding e fontSize, não a altura fixa.": "Taille du bouton : contrôle padding et fontSize, pas une hauteur fixe.",
            "Estica o botão na largura disponível do pai.": "Étend le bouton sur la largeur disponible du parent.",
            "Ícone exibido antes do texto. Mutuamente exclusivo com iconEnd.": "Icône avant le texte. Incompatible avec iconEnd.",
            "Ícone exibido depois do texto. Mutuamente exclusivo com iconStart.": "Icône après le texte. Incompatible avec iconStart.",
            "Navega via Redirect.to(href) ao clicar. Mutuamente exclusivo com onClick.": "Navigation via Redirect.to(href) au clic. Incompatible avec onClick.",
            "Callback executado ao clicar. Mutuamente exclusivo com href.": "Callback exécuté au clic. Incompatible avec href.",
            "iconStart e iconEnd são mutuamente exclusivos": "iconStart et iconEnd sont incompatibles", "href e onClick são mutuamente exclusivos": "href et onClick sont incompatibles",
            "href ou onClick é obrigatório — ao menos um deve ser definido": "href ou onClick est requis ; au moins un doit être défini",
            "Três estilos de preenchimento: filled, outlined e text.": "Trois styles : filled, outlined et text.", "Variação de cor semântica sobre o estilo FILLED.": "Variantes de couleur sémantique du style FILLED.",
            "Três tamanhos: small, medium (padrão) e large — afetam padding e fontSize, não a altura fixa.": "Trois tailles : small, medium (par défaut) et large ; elles modifient padding et fontSize, pas une hauteur fixe.",
            "Ícone no início ou no fim do texto.": "Icône avant ou après le texte.", "Navega para uma rota ao clicar, em vez de executar um callback.": "Navigue vers une route au clic au lieu d’exécuter un callback.",
            "Salvar": "Enregistrer", "Ir para produtos": "Voir les produits", "Variant": "Variante", "Color": "Couleur", "Sizes": "Tailles", "Icons": "Icônes", "Full width": "Pleine largeur", "Link button": "Bouton-lien",
            "Contained": "Plein", "Outlined": "Contour", "Text": "Texte", "Primary": "Primaire", "Success": "Succès", "Danger": "Danger", "Secondary": "Secondaire", "Small": "Petit", "Medium": "Moyen", "Large": "Grand", "Delete": "Supprimer", "Send": "Envoyer"
        },
        "de-DE": {
            "Botão com variações de cor semântica, preenchimento e tamanho, inspirado na API do MUI Button.": "Button mit semantischen Farb-, Stil- und Größenvarianten, inspiriert von der MUI-Button-API.",
            "Conteúdo textual do botão.": "Textinhalt des Buttons.", "Cor semântica do botão.": "Semantische Buttonfarbe.",
            "Preenchimento visual — equivalente ao 'variant' do MUI (contained/outlined/text).": "Visueller Stil, entsprechend der MUI-Variante (contained/outlined/text).",
            "Tamanho do botão — controla padding e fontSize, não a altura fixa.": "Buttongröße: steuert padding und fontSize, nicht eine feste Höhe.", "Estica o botão na largura disponível do pai.": "Streckt den Button auf die verfügbare Breite des Elternelements.",
            "Ícone exibido antes do texto. Mutuamente exclusivo com iconEnd.": "Symbol vor dem Text. Schließt iconEnd aus.", "Ícone exibido depois do texto. Mutuamente exclusivo com iconStart.": "Symbol nach dem Text. Schließt iconStart aus.",
            "Navega via Redirect.to(href) ao clicar. Mutuamente exclusivo com onClick.": "Navigiert beim Klick über Redirect.to(href). Schließt onClick aus.", "Callback executado ao clicar. Mutuamente exclusivo com href.": "Beim Klick ausgeführter Callback. Schließt href aus.",
            "iconStart e iconEnd são mutuamente exclusivos": "iconStart und iconEnd schließen sich aus", "href e onClick são mutuamente exclusivos": "href und onClick schließen sich aus", "href ou onClick é obrigatório — ao menos um deve ser definido": "href oder onClick ist erforderlich; mindestens eines muss gesetzt sein",
            "Três estilos de preenchimento: filled, outlined e text.": "Drei Stile: filled, outlined und text.", "Variação de cor semântica sobre o estilo FILLED.": "Semantische Farbvarianten für den Stil FILLED.", "Três tamanhos: small, medium (padrão) e large — afetam padding e fontSize, não a altura fixa.": "Drei Größen: small, medium (Standard) und large; sie ändern padding und fontSize, nicht eine feste Höhe.",
            "Ícone no início ou no fim do texto.": "Symbol vor oder nach dem Text.", "Navega para uma rota ao clicar, em vez de executar um callback.": "Navigiert beim Klick zu einer Route, statt einen Callback auszuführen.",
            "Salvar": "Speichern", "Ir para produtos": "Zu den Produkten", "Variant": "Variante", "Color": "Farbe", "Sizes": "Größen", "Icons": "Symbole", "Full width": "Volle Breite", "Link button": "Link-Button",
            "Contained": "Gefüllt", "Outlined": "Umrandet", "Text": "Text", "Primary": "Primär", "Success": "Erfolg", "Danger": "Gefahr", "Secondary": "Sekundär", "Small": "Klein", "Medium": "Mittel", "Large": "Groß", "Delete": "Löschen", "Send": "Senden"
        },
        "zh-CN": {
            "Botão com variações de cor semântica, preenchimento e tamanho, inspirado na API do MUI Button.": "受 MUI Button API 启发，支持语义颜色、样式和尺寸变体的按钮。",
            "Conteúdo textual do botão.": "按钮文本。", "Cor semântica do botão.": "按钮的语义颜色。", "Preenchimento visual — equivalente ao 'variant' do MUI (contained/outlined/text).": "视觉样式，对应 MUI variant（contained/outlined/text）。",
            "Tamanho do botão — controla padding e fontSize, não a altura fixa.": "按钮尺寸控制 padding 和 fontSize，不设置固定高度。", "Estica o botão na largura disponível do pai.": "将按钮拉伸至父容器的可用宽度。",
            "Ícone exibido antes do texto. Mutuamente exclusivo com iconEnd.": "文本前的图标，与 iconEnd 互斥。", "Ícone exibido depois do texto. Mutuamente exclusivo com iconStart.": "文本后的图标，与 iconStart 互斥。", "Navega via Redirect.to(href) ao clicar. Mutuamente exclusivo com onClick.": "点击时通过 Redirect.to(href) 导航，与 onClick 互斥。", "Callback executado ao clicar. Mutuamente exclusivo com href.": "点击时执行的回调，与 href 互斥。",
            "iconStart e iconEnd são mutuamente exclusivos": "iconStart 和 iconEnd 互斥", "href e onClick são mutuamente exclusivos": "href 和 onClick 互斥", "href ou onClick é obrigatório — ao menos um deve ser definido": "href 或 onClick 必须至少设置一个",
            "Três estilos de preenchimento: filled, outlined e text.": "三种样式：filled、outlined 和 text。", "Variação de cor semântica sobre o estilo FILLED.": "FILLED 样式的语义颜色变体。", "Três tamanhos: small, medium (padrão) e large — afetam padding e fontSize, não a altura fixa.": "三种尺寸：small、medium（默认）和 large；仅影响 padding 和 fontSize。", "Ícone no início ou no fim do texto.": "文本前或后的图标。", "Navega para uma rota ao clicar, em vez de executar um callback.": "点击时导航到路由，而不是执行回调。",
            "Salvar": "保存", "Ir para produtos": "前往产品", "Variant": "变体", "Color": "颜色", "Sizes": "尺寸", "Icons": "图标", "Full width": "全宽", "Link button": "链接按钮",
            "Contained": "填充", "Outlined": "轮廓", "Text": "文本", "Primary": "主要", "Success": "成功", "Danger": "危险", "Secondary": "次要", "Small": "小", "Medium": "中", "Large": "大", "Delete": "删除", "Send": "发送"
        },
        "ja-JP": {
            "Botão com variações de cor semântica, preenchimento e tamanho, inspirado na API do MUI Button.": "MUI Button API を参考にした、セマンティックカラー、スタイル、サイズのバリエーションを持つボタンです。",
            "Conteúdo textual do botão.": "ボタンのテキストです。", "Cor semântica do botão.": "ボタンのセマンティックカラーです。", "Preenchimento visual — equivalente ao 'variant' do MUI (contained/outlined/text).": "MUI variant（contained/outlined/text）に相当する表示スタイルです。",
            "Tamanho do botão — controla padding e fontSize, não a altura fixa.": "ボタンサイズは padding と fontSize を制御し、高さは固定しません。", "Estica o botão na largura disponível do pai.": "親要素の利用可能な幅までボタンを広げます。",
            "Ícone exibido antes do texto. Mutuamente exclusivo com iconEnd.": "テキストの前に表示するアイコンで、iconEnd とは同時に使えません。", "Ícone exibido depois do texto. Mutuamente exclusivo com iconStart.": "テキストの後に表示するアイコンで、iconStart とは同時に使えません。", "Navega via Redirect.to(href) ao clicar. Mutuamente exclusivo com onClick.": "クリック時に Redirect.to(href) で移動します。onClick とは同時に使えません。", "Callback executado ao clicar. Mutuamente exclusivo com href.": "クリック時に実行するコールバックです。href とは同時に使えません。",
            "iconStart e iconEnd são mutuamente exclusivos": "iconStart と iconEnd は同時に使えません", "href e onClick são mutuamente exclusivos": "href と onClick は同時に使えません", "href ou onClick é obrigatório — ao menos um deve ser definido": "href または onClick の少なくとも一方が必要です",
            "Três estilos de preenchimento: filled, outlined e text.": "filled、outlined、text の 3 つのスタイルです。", "Variação de cor semântica sobre o estilo FILLED.": "FILLED スタイルのセマンティックカラーバリエーションです。", "Três tamanhos: small, medium (padrão) e large — afetam padding e fontSize, não a altura fixa.": "small、medium（デフォルト）、large の 3 サイズで、padding と fontSize に影響します。", "Ícone no início ou no fim do texto.": "テキストの前または後のアイコンです。", "Navega para uma rota ao clicar, em vez de executar um callback.": "コールバックを実行せず、クリック時にルートへ移動します。",
            "Salvar": "保存", "Ir para produtos": "製品へ移動", "Variant": "バリエーション", "Color": "色", "Sizes": "サイズ", "Icons": "アイコン", "Full width": "全幅", "Link button": "リンクボタン",
            "Contained": "塗りつぶし", "Outlined": "アウトライン", "Text": "テキスト", "Primary": "プライマリ", "Success": "成功", "Danger": "危険", "Secondary": "セカンダリ", "Small": "小", "Medium": "中", "Large": "大", "Delete": "削除", "Send": "送信"
        }
    };

    const externalCatalogMessages = root.DisgustCatalogTranslations || {};
    const catalogMessages = Object.fromEntries(LANGUAGES
        .filter(language => language.locale !== DEFAULT_LOCALE)
        .map(language => [language.locale, {
            ...(externalCatalogMessages[language.locale] || {}),
            ...(builtInCatalogMessages[language.locale] || {})
        }]));

    function normalizeLocale(candidate) {
        if (!candidate) return DEFAULT_LOCALE;
        const exact = LANGUAGES.find(item => item.locale.toLowerCase() === candidate.toLowerCase());
        if (exact) return exact.locale;
        const language = candidate.slice(0, 2).toLowerCase();
        return LANGUAGES.find(item => item.locale.slice(0, 2).toLowerCase() === language)?.locale || DEFAULT_LOCALE;
    }

    function initialLocale(storage, navigatorLanguage) {
        let saved;
        try { saved = storage?.getItem(STORAGE_KEY); } catch { saved = null; }
        return normalizeLocale(saved || navigatorLanguage);
    }

    function translate(locale, key, params = {}) {
        const template = messages[normalizeLocale(locale)]?.[key] ?? messages[DEFAULT_LOCALE][key] ?? key;
        return Object.entries(params).reduce((value, [name, replacement]) =>
            value.replaceAll(`{${name}}`, String(replacement)), template);
    }

    function translateCatalog(locale, value) {
        const normalized = normalizeLocale(locale);
        if (normalized === DEFAULT_LOCALE || typeof value !== "string") return value;
        return catalogMessages[normalized]?.[value] ?? value;
    }

    const api = { DEFAULT_LOCALE, LANGUAGES, messages, catalogMessages, normalizeLocale, initialLocale, translate, translateCatalog, STORAGE_KEY };
    root.DisgustI18n = api;
    if (typeof module !== "undefined" && module.exports) module.exports = api;
})(typeof window !== "undefined" ? window : globalThis);
